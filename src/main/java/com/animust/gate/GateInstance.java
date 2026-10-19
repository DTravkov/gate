package com.animust.gate;

import java.util.HashMap;
import java.util.Map;

class GateInstance {
    private GateClass klass;
    private final Map<String, Object> fields = new HashMap<>();

    GateInstance(GateClass klass){
        this.klass = klass;
    }

    @Override
    public String toString() {
        return klass.name + " instance";
    }

    Object get(Token name){
        if (fields.containsKey(name.lexeme)){
            return fields.get(name.lexeme);
        }
        GateFunction method = klass.findMethod(name.lexeme);
        if(method != null){
            return method.bind(this);
        }
        throw new RuntimeError(name,
                "Undefined property '" + name.lexeme + "'.");
    }

    void set(Token name, Object value){
        fields.put(name.lexeme, value);
    }
}
