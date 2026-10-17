package com.animust.gate;

import java.util.ArrayList;
import java.util.List;

class Interpreter implements  Expr.Visitor<Object>,
                              Stmt.Visitor<Void>
{

    final Environment globals = new Environment();
    private Environment environment = globals;

    private static class BreakException extends RuntimeError{
        BreakException(Token token, String message) {
            super(token, message);
        }
    };

    Interpreter() {
        globals.define("clock", new GateCallable() {
            @Override
            public int arity() { return 0; }

            @Override
            public Object call(Interpreter interpreter,
                               List<Object> arguments) {
                return (double)System.currentTimeMillis() / 1000.0;
            }

            @Override
            public String toString() { return "<native function>"; }
        });
    }

    void interpret(List<Stmt> statements){
        try{
            for(Stmt statement : statements){
                execute(statement);
            }
        }catch (BreakException err) {
            Gate.runtimeError(err);
        }
        catch (RuntimeError err){
            Gate.runtimeError(err);
        }


    }

//    void interpret(Expr expression){
//        try{
//            IO.println(prettyOutput(evaluate(expression)));
//        }
//        catch (RuntimeError err){
//            Gate.runtimeError(err);
//        }
//    }



    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
        evaluate(stmt.expression);
        return null;
    }

    @Override
    public Void visitFunctionStmt(Stmt.Function stmt) {
        GateFunction function = new GateFunction(stmt, environment);
        environment.define(stmt.name.lexeme, function);
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        Object value = evaluate(stmt.expression);
        IO.println(prettyOutput(value));
        return null;
    }

    @Override
    public Void visitReturnStmt(Stmt.Return stmt) {
        Object value = null;
        if(stmt.value != null)
            value = evaluate(stmt.value);
        throw new Return(value);
    }

    @Override
    public Void visitVarStmt(Stmt.Var stmt) {
        Object value = null;
        if(stmt.initializer != null){
            value = evaluate(stmt.initializer);
        }
        environment.define(stmt.name.lexeme, value);
        return null;
    }

    @Override
    public Void visitBlockStmt(Stmt.Block stmt) {
        executeBlock(stmt.statements, new Environment(environment));
        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While stmt) {
        whileLoop(stmt.condition, stmt.body);
        return null;
    }

    @Override
    public Void visitForStmt(Stmt.For stmt) {
        whileLoop(stmt.condition, stmt.body);
        return null;
    }

    private void whileLoop(Expr condition, Stmt body){
        try{
            while(isTruthy(evaluate(condition))){
                execute(body);
            }
        }
        catch (BreakException err){
            return;
        }

    }

    @Override
    public Void visitIfStmt(Stmt.If stmt) {

        Object conditionValue = evaluate(stmt.condition);

        if(isTruthy(conditionValue)){
            execute(stmt.thenBranch);
        }
        else if(stmt.elseBranch != null){
            execute(stmt.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitBreakStmt(Stmt.Break stmt) {
        throw new BreakException(stmt.breakToken, "Illegal statement");
    }

    void executeBlock(List<Stmt> statements, Environment environment){
        Environment previous = this.environment;
        try{
            this.environment = environment;

            for(Stmt statement: statements){
                execute(statement);
            }
        }
        finally {
            this.environment = previous;
        }
    }


    @Override
    public Object visitBinaryExpr(Expr.Binary expr) {
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);
        switch (expr.operator.type){
            case GREATER:
                checkNumberOperands(expr.operator, left, right);
                return (double)left > (double)right;
            case GREATER_EQUAL:
                checkNumberOperands(expr.operator, left, right);
                return (double)left >= (double)right;
            case LESS:
                checkNumberOperands(expr.operator, left, right);
                return (double)left < (double)right;
            case LESS_EQUAL:
                checkNumberOperands(expr.operator, left, right);
                return (double)left <= (double)right;

            case BANG_EQUAL: return !isEqual(left, right);
            case EQUAL_EQUAL: return isEqual(left, right);

            case PLUS:
                if (left instanceof Double && right instanceof Double){
                    return (double)left + (double)right;
                }
                else if(left instanceof String && right instanceof String){
                    return (String)left + (String)right;
                }
                else if(left instanceof String && right instanceof Double
                        ||
                        left instanceof Double && right instanceof String){
                    return prettyString(left) + prettyString(right);
                }

                throw new RuntimeError(expr.operator,
                        "Operands must be of the same type.");
            case MINUS:
                checkNumberOperands(expr.operator, left, right);
                return (double)left - (double) right;
            case STAR:
                checkNumberOperands(expr.operator, left, right);
                return (double)left * (double) right;
            case SLASH:
                checkNumberOperands(expr.operator, left, right);
                if(Double.compare((double) right, (double) 0) == 0){
                    throw new RuntimeError(expr.operator, "Division by zero");
                }
                return (double)left / (double) right;
        }
        return null;
    }

    @Override
    public Object visitCallExpr(Expr.Call expr) {
        Object callee = evaluate(expr.callee);

        List<Object> arguments = new ArrayList<>();
        for (Expr argument : expr.arguments) {
            arguments.add(evaluate(argument));
        }

        if (!(callee instanceof GateCallable)) {
            throw new RuntimeError(expr.paren,
                    "Can only call functions and classes.");
        }

        GateCallable function = (GateCallable)callee;

        if (arguments.size() != function.arity()) {
            throw new RuntimeError(expr.paren, "Expected " +
                    function.arity() + " arguments but got " +
                    arguments.size() + ".");
        }

        return function.call(this, arguments);
    }

    @Override
    public Object visitGroupingExpr(Expr.Grouping expr) {
        return evaluate(expr.expression);
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        return expr.value;
    }

    @Override
    public Object visitLogicalExpr(Expr.Logical expr) {
        Object left = evaluate(expr.left);

        if(expr.operator.type == TokenType.OR){
            if(isTruthy(left)) return left;
        }
        else{
            if(!isTruthy(left)) return left;
        }

        return evaluate(expr.right);
    }

    @Override
    public Object visitUnaryExpr(Expr.Unary expr) {
        Object right = evaluate(expr.right);

        switch (expr.operator.type){
            case MINUS:
                checkNumberOperand(expr.operator, right);
                return -(double)right;
            case BANG:
                return !isTruthy(right);
        }

        return null;
    }

    @Override
    public Object visitAssignExpr(Expr.Assign expr) {
        Object value = evaluate(expr.value);
        environment.assign(expr.name, value);
        return value;
    }

    @Override
    public Object visitVariableExpr(Expr.Variable expr) {
        Object value = environment.get(expr.name);
        if(value == null){
            throw new RuntimeError(expr.name, "Uninitialized variable access");
        }
        return environment.get(expr.name);
    }

    @Override
    public Object visitTernaryExpr(Expr.Ternary expr) {
        if(isTruthy(evaluate(expr.condition))){
            return evaluate(expr.trueExpr);
        }
        return evaluate(expr.falseExpr);
    }

    private void execute(Stmt statement){
        statement.accept(this);
    }

    protected Object evaluate(Expr expr){
        return expr.accept(this);
    }


    protected String prettyOutput(Object obj){
        if(obj instanceof String) return "\"" + obj + "\"";
        return prettyString(obj);
    }
    protected String prettyString(Object obj){
        if(obj instanceof Double){
            String text = obj.toString();
            if(text.endsWith(".0")){
                text = text.substring(0, text.length() - 2);
            }
            return text;
        }
        if(obj == null) return "none";

        return obj.toString();
    }


    private void checkNumberOperand(Token operatorToken, Object obj){
        if(obj instanceof Double) return;
        throw new RuntimeError(operatorToken, "Operand must be a number.");
    }
    private void checkNumberOperands(Token operatorToken, Object left, Object right){
        if(left instanceof Double && right instanceof Double) return;
        throw new RuntimeError(operatorToken, "Operands must be numbers.");
    }

    private boolean isTruthy(Object obj){
        if(obj == null) return false;
        if(obj instanceof Boolean) return (boolean) obj;
        return true;
    }

    private boolean isEqual(Object left, Object right){
        if(left == null && right == null) return true;
        if(left == null) return false;
        return left.equals(right);
    }
}
