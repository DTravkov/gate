package com.animust.gate;

import java.util.List;

class GateLambda implements GateCallable{

    private final Expr.Lambda expression;
    private final Environment closure;

    GateLambda(Expr.Lambda expression, Environment closure){
        this.closure = closure;
        this.expression = expression;
    }

    @Override
    public int arity() {
        return expression.params.size();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        Environment environment = new Environment(closure);
        for(int i = 0; i < expression.params.size();i++){
            environment.define(
                    expression.params.get(i).lexeme,
                    arguments.get(i)
            );
        }
        try{
            interpreter.executeBlock(expression.body, environment);
        }
        catch (Return returnValue){
            return returnValue.value;
        }
        return null;
    }

    @Override
    public String toString() {
        return "<lambda " + expression.hashCode() + ">";
    }
}
