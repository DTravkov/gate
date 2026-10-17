package com.animust.gate;

import java.util.List;

interface GateCallable {

    int arity();

    Object call(Interpreter interpreter, List<Object> arguments);

}