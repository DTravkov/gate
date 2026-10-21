package com.animust.gate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Interpreter implements  Expr.Visitor<Object>,
                              Stmt.Visitor<Void>
{

    final Environment globals = new Environment(null);
    private Environment environment = globals;
    private final Map<Expr, Integer> locals = new HashMap<>();

    private static class BreakException extends RuntimeError{
        BreakException(Token token, String message) {
            super(token, message);
        }
    };

    Interpreter() {
        initNativeLib(globals);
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

    void initNativeLib(Environment environment){
        NativeLibrary.members.forEach(
                (s, gateCallable) ->
                        environment.define(s, gateCallable)
        );
    }


    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
        evaluate(stmt.expression);
        return null;
    }

    @Override
    public Void visitFunctionStmt(Stmt.Function stmt) {
        GateFunction function = new GateFunction(stmt, environment, false);
        environment.define(stmt.name.lexeme, function);
        return null;
    }

    @Override
    public Void visitClassStmt(Stmt.Class stmt) {

        Object superclass = null;
        if (stmt.superclass != null) {
            superclass = evaluate(stmt.superclass);
            if (!(superclass instanceof GateClass)) {
                throw new RuntimeError(stmt.superclass.name,
                        "Superclass must be a class.");
            }
        }

        environment.define(stmt.name.lexeme, null);

        if (stmt.superclass != null) {
            environment = new Environment(environment);
            environment.define("super", superclass);
        }

        Map<String, GateFunction> methods = new HashMap<>();

        for(Stmt.Function method : stmt.methods){
            GateFunction function = new GateFunction(method, environment,
                                            method.name.lexeme.equals("init"));
            methods.put(method.name.lexeme, function);
        }

        GateClass klass = new GateClass(stmt.name.lexeme,
                (GateClass) superclass, methods);

        if (superclass != null) {
            environment = environment.enclosing;
        }

        environment.assign(stmt.name, klass);
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        Object value = evaluate(stmt.expression);
        IO.println(value);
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
                    "Can only call functions, classes and their methods.");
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
    public Object visitLambdaExpr(Expr.Lambda expr) {
        Stmt.Function declaration = new Stmt.Function(null,expr.params,expr.body,FunctionType.LAMBDA);
        return new GateFunction(declaration, environment, false);
    }

    @Override
    public Object visitGetExpr(Expr.Get expr) {
        Object object = evaluate(expr.object);
        if(object instanceof GateInstance){
            return ((GateInstance) object).get(expr.name);
        }

        throw new RuntimeError(expr.name,
                "Not an instance, cannot access properties.");
    }

    @Override
    public Object visitSetExpr(Expr.Set expr) {
        Object object = evaluate(expr.object);

        if(!(object instanceof GateInstance)){
            throw new RuntimeError(expr.name,
                    "Not an instance, cannot set fields");
        }

        Object value = evaluate(expr.value);
        ((GateInstance) object).set(expr.name, value);

        return value;
    }

    @Override
    public Object visitSuperExpr(Expr.Super expr) {
        Integer distance = locals.get(expr);
        GateClass superclass = (GateClass)environment.getAt(
                distance, "super");
        GateInstance object = (GateInstance)environment.getAt(
                distance - 1, "this");

        GateFunction method = superclass.findMethod(expr.method.lexeme);

        if (method == null) {
            throw new RuntimeError(expr.method,
                    "Undefined property '" + expr.method.lexeme + "'.");
        }

        return method.bind(object);
    }

    @Override
    public Object visitThisExpr(Expr.This expr) {
        return lookUpVariable(expr.keyword, expr);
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

        Integer distance = locals.get(expr);
        if(distance != null){
            environment.assignAt(distance, expr.name, value);
        }
        else{
            globals.assign(expr.name, value);
        }
        environment.assign(expr.name, value);
        return value;
    }

    @Override
    public Object visitVariableExpr(Expr.Variable expr) {
        return lookUpVariable(expr.name, expr);
    }

    private Object lookUpVariable(Token name, Expr expr){
        Integer distance = locals.get(expr);
        if(distance != null){
            return environment.getAt(distance, name.lexeme);
        }
        else{
            return globals.get(name);
        }
    }

    @Override
    public Object visitTernaryExpr(Expr.Ternary expr) {
        if(isTruthy(evaluate(expr.condition))){
            return evaluate(expr.trueExpr);
        }
        return evaluate(expr.falseExpr);
    }

    @Override
    public Object visitVectorExpr(Expr.Vector expr) {
        List<Object> vector = new ArrayList<>();
        for(Expr elem : expr.elements){
            vector.add(evaluate(elem));
        }
        return vector.toString();
    }

    private void execute(Stmt statement){
        statement.accept(this);
    }

    void resolve(Expr expr, int depth){
        locals.put(expr, depth);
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
