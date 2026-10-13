package com.animust.gate;

import java.util.HashMap;
import java.util.Map;

class Flags {

    enum Flag{
        ZORP
    }
    private static Map<String, Flag> map = new HashMap<>();

    static {
        map.put("--zorp", Flag.ZORP);
        map.put("-zorp", Flag.ZORP);
    }

    private Flags(){}

    static Flag of(String flagArgument){
        if(map.containsKey(flagArgument)){
            return map.get(flagArgument);
        }
        return null;
    }
}

