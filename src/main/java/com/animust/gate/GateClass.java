package com.animust.gate;

import java.util.List;
import java.util.Map;

class GateClass extends GateInstance implements GateCallable{
    final String name;
    private final Map<String, GateFunction> methods;
    final GateClass superclass;

    GateClass(String name, GateClass superclass,
             Map<String, GateFunction> methods) {
        this.superclass = superclass;
        super(null);
        this.name = name;
        this.methods = methods;
        this.klass = this;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public int arity() {
        GateFunction initializer = findMethod("init");
        if(initializer == null) return 0;
        return initializer.arity();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        GateInstance instance = new GateInstance(this);
        GateFunction initializer = findMethod("init");
        if(initializer != null){
            initializer.bind(instance).call(interpreter, arguments);
        }
        return instance;
    }



    GateFunction findMethod(String name){
        if(methods.containsKey(name)){
            return methods.get(name);
        }

        if (superclass != null) {
            return superclass.findMethod(name);
        }

        return null;
    }
}
