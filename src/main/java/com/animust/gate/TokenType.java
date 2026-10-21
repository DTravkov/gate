package com.animust.gate;

enum TokenType {

    //single symbol tokens
    LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, LEFT_BRACKET, RIGHT_BRACKET,
    SEMICOLON, COLON, COMMA, DOT,
    PLUS, MINUS, STAR, MOD,
    BANG, QUESTION, EQUAL, GREATER, LESS,
    SLASH,


    //double symbol tokens
    INCR, DECR,
    BANG_EQUAL, EQUAL_EQUAL, GREATER_EQUAL, LESS_EQUAL,

    // literals
    IDENTIFIER, STRING, NUMBER,

    // keywords
    VAR,
    FN, RETURN,
    CLASS, SUPER, THIS,
    NONE, TRUE, FALSE, AND, OR,
    IF, ELSE, BREAK, ELIF, WHILE, FOR,
    PRINT, EOF

}
