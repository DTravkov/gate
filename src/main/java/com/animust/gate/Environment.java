package com.animust.gate;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    final Environment enclosing;

    Environment(){
        this.enclosing = null;
    }

    Environment(Environment enclosing){
        this.enclosing = enclosing;
    }

    private final Map<String, Object> values = new HashMap<>();

    void assignAt(int distance, Token name, Object value){
        ancestor(distance).values.put(name.lexeme, value);
    }

    void assign(Token name, Object value){
        if(values.containsKey(name.lexeme)){
            values.put(name.lexeme, value);
            return;
        }

        if(enclosing != null){
            enclosing.assign(name, value);
            return;
        }

        throw new RuntimeError(name,
                "Undefined variable '" + name.lexeme + "'.");
    }

    void define(String name, Object value){
        values.put(name, value);
    }

    Object getAt(Integer distance, String name){
        return ancestor(distance).values.get(name);
    }

    Environment ancestor(int distance){
        Environment environmentPointer = this;
        for(int i = 0; i < distance;i++){
            environmentPointer = environmentPointer.enclosing;
        }
        return environmentPointer;
    }

    Object get(Token name){
        if(values.containsKey(name.lexeme)){
            return values.get(name.lexeme);
        }

        if(enclosing != null) return enclosing.get(name);

        throw new RuntimeError(name,
                "Undefined variable '" + name.lexeme + "'.");
    }
}
