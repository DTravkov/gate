package com.animust.gate;

import java.util.List;

class GateFunction implements GateCallable{

    private final Stmt.Function declaration;
    private final Environment closure;
    private boolean isInitializer;

    GateFunction(Stmt.Function declaration, Environment closure, boolean isInitializer){
        this.closure = closure;
        this.declaration = declaration;
        this.isInitializer = isInitializer;
    }

    @Override
    public int arity() {
        return declaration.params.size();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        Environment environment = new Environment(closure);
        for(int i = 0; i < declaration.params.size();i++){
            environment.define(
                    declaration.params.get(i).lexeme,
                    arguments.get(i)
            );
        }
        try{
            interpreter.executeBlock(declaration.body, environment);
        }
        catch (Return returnValue){
            if(isInitializer) return closure.getAt(0, "this");

            return returnValue.value;
        }

        if(isInitializer) return closure.getAt(0, "this");

        return null;
    }

    GateFunction bind(GateInstance instance){
        Environment environment = new Environment();
        environment.define("this", instance);
        return new GateFunction(declaration, environment, isInitializer);
    }

    @Override
    public String toString() {
        return "<function " + declaration.name.lexeme + ">";
    }
}
