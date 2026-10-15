package com.animust.gate;

import java.util.HashMap;
import java.util.Map;

import static com.animust.gate.TokenType.*;
import static com.animust.gate.TokenType.ELIF;
import static com.animust.gate.TokenType.ELSE;
import static com.animust.gate.TokenType.FALSE;
import static com.animust.gate.TokenType.FOR;
import static com.animust.gate.TokenType.IF;
import static com.animust.gate.TokenType.NONE;
import static com.animust.gate.TokenType.OR;
import static com.animust.gate.TokenType.PRINT;
import static com.animust.gate.TokenType.RETURN;
import static com.animust.gate.TokenType.SUPER;
import static com.animust.gate.TokenType.THIS;
import static com.animust.gate.TokenType.TRUE;
import static com.animust.gate.TokenType.VAR;
import static com.animust.gate.TokenType.WHILE;

public class Dialect {


    static Map<String, TokenType> zorp(){
        Map<String, TokenType> keywords = new HashMap<>();
        keywords.put("zood",    AND);
        keywords.put("&&",    AND);
        keywords.put("class",  CLASS);
        keywords.put("decl",    DECL);
        keywords.put("zap",    VAR);
        keywords.put("else",   ELSE);
        keywords.put("elif",     ELIF);
        keywords.put("foo",  FALSE);
        keywords.put("for",    FOR);
        keywords.put("if",     IF);
        keywords.put("none",    NONE);
        keywords.put("zoor",     OR);
        keywords.put("||",      OR);
        keywords.put("zip",  PRINT);
        keywords.put("return", RETURN);
        keywords.put("super",  SUPER);
        keywords.put("this",   THIS);
        keywords.put("too",   TRUE);
        keywords.put("while",  WHILE);
        keywords.put("break",  BREAK);
        return keywords;
    }



    static Map<String, TokenType> standart(){
        Map<String, TokenType> keywords = new HashMap<>();
        keywords.put("and",    AND);
        keywords.put("&&",    AND);
        keywords.put("class",  CLASS);
        keywords.put("decl",    DECL);
        keywords.put("var",    VAR);
        keywords.put("else",   ELSE);
        keywords.put("elif",     ELIF);
        keywords.put("false",  FALSE);
        keywords.put("for",    FOR);
        keywords.put("if",     IF);
        keywords.put("none",    NONE);
        keywords.put("or",     OR);
        keywords.put("||",      OR);
        keywords.put("print",  PRINT);
        keywords.put("return", RETURN);
        keywords.put("super",  SUPER);
        keywords.put("this",   THIS);
        keywords.put("true",   TRUE);
        keywords.put("while",  WHILE);
        keywords.put("break",  BREAK);
        return keywords;
    }
}
