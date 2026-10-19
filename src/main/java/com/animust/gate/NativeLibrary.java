package com.animust.gate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class NativeLibrary {
    final static Map<String, GateCallable> members = new HashMap<>();

    static {
        members.put("clock", clockFn());
        members.put("print", printFn());
        members.put("println", printlnFn());
        members.put("random", randomFn());
    };

    private static GateCallable clockFn(){
        return new GateCallable() {
            @Override
            public int arity() { return 0; }

            @Override
            public Object call(Interpreter interpreter,
                               List<Object> arguments) {
                return (double)System.currentTimeMillis() / 1000.0;
            }

            @Override
            public String toString() { return "<native function>"; }
        };
    }

    private static GateCallable printFn(){
        return new GateCallable() {
            @Override
            public int arity() { return 1; }

            @Override
            public Object call(Interpreter interpreter,
                               List<Object> arguments) {
                System.out.print(arguments.getFirst());
                return null;
            }

            @Override
            public String toString() { return "<native function>"; }
        };
    }

    private static GateCallable printlnFn(){
        return new GateCallable() {
            @Override
            public int arity() { return 1; }

            @Override
            public Object call(Interpreter interpreter,
                               List<Object> arguments) {
                System.out.println(arguments.getFirst());
                return null;
            }

            @Override
            public String toString() { return "<native function>"; }
        };
    }

    private static GateCallable randomFn(){
        return new GateCallable() {
            @Override
            public int arity() { return 0; }

            @Override
            public Object call(Interpreter interpreter,
                               List<Object> arguments) {
                return Math.random();
            }

            @Override
            public String toString() { return "<native function>"; }
        };
    }

}
