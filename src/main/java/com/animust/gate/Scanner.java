package com.animust.gate;

import java.util.*;

import static com.animust.gate.TokenType.*;

class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<Token>();
    private int start = 0;
    private int current = 0;
    private int line = 1;

    private static final Map<String, TokenType> keywords = Dialect.standart();


    Scanner(String source) {
        this.source = source;
    }

    List<Token> scanTokens(){
        while(!isEnded()){
            start = current;
            scanToken();
        }

        tokens.add(new Token(EOF, "", null, line));
        return tokens;
    }

    private void scanToken(){
        char c = advance();
        switch (c) {
            case '(': addToken(LEFT_PAREN); break;
            case ')': addToken(RIGHT_PAREN); break;
            case '{': addToken(LEFT_BRACE); break;
            case '[': addToken(LEFT_BRACKET); break;
            case ']': addToken(RIGHT_BRACKET); break;
            case '}': addToken(RIGHT_BRACE); break;
            case ';': addToken(SEMICOLON); break;
            case ':': addToken(COLON); break;
            case '.': addToken(DOT); break;
            case ',': addToken(COMMA); break;
            case '+': addToken(PLUS); break;
            case '-': addToken(MINUS); break;
            case '*': addToken(STAR); break;
            case '!': addToken(match('=') ? BANG_EQUAL : BANG); break;
            case '?': addToken(QUESTION); break;
            case '>': addToken(match('=') ? GREATER_EQUAL : GREATER); break;
            case '<': addToken(match('=') ? LESS_EQUAL : LESS); break;
            case '=': addToken(match('=') ? EQUAL_EQUAL : EQUAL); break;
            case '|': if (match('|')){
                        addToken(OR);
                        break;
                    }
            case '&': if (match('&')){
                        addToken(AND);
                        break;
                    }
            case '/':
                slash();
                break;

            case ' ' : break;
            case '\r': break;
            case '\t': break;

            case '\n':
                line++;
                break;

            case '"' : string(); break;


            default:
                if(isDigit(c)) {
                    number();
                }
                else if(isAlpha(c)){
                    identifier();
                }
                else{
                    Gate.error(line, String.format("Unexpected character '%c'", c));
                }
        }
    }



    private boolean isDigit(char c){
        return c >= '0' && c <='9';
    }

    private boolean isAlpha(char c){
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_';
    }

    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }

    private void slash(){
        char next = peek();
        if (next == '/'){
            while(peek() != '\n' && !isEnded()) advance();
        }
        else if (next == '*'){
            advance();
            Stack<String> st = new Stack<>();
            st.push(String.valueOf("/*"));
            while(!isEnded()){
                String pair = String.valueOf(peek()).concat(String.valueOf(peekNext()));
                if(pair.equals("*/")){
                    if (st.peek().equals("/*")){
                        st.pop();
                        advance();
                        advance();
                    }
                    else st.push(")");

                }else if (pair.equals("/*")){
                    st.push("/*");
                }
                if(st.empty()) break;
                advance();
            }
            if(!st.empty()){
                Gate.error(line, "Invalid multiline comment found");
            }

        }
        else {
            addToken(SLASH);
        }
    }
    private void identifier(){
        while(isAlphaNumeric(peek())) advance();

        String word = source.substring(start, current);
        TokenType type = keywords.get(word);
        if(type == null) type = IDENTIFIER;

        addToken(type);

    }

    private void number(){
        while(isDigit(peek())) advance();

        if (peek() == '.' && isDigit(peekNext())){
            advance();
            while(isDigit(peek())){
                advance();
            }
        }

        addToken(NUMBER,
                Double.parseDouble(source.substring(start, current)));
    }

    private void string(){
        while(peek() != '"' && !isEnded()){
            if(peek() == '\n') line++;
            advance();
        }
        if(isEnded()){
            Gate.error(line, "String is not enclosed");
            return;
        }

        advance();

        addToken(STRING, source.substring(start+1,current-1));

    }

    private char advance(){
        return source.charAt(current++);
    }

    private char peek() {
        if (isEnded()) return '\0';
        return source.charAt(current);
    }

    private char peekNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    private boolean match(char expected){
        if(isEnded()) return false;
        if(source.charAt(current) != expected) return false;
        current++;
        return true;
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal){
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }

    private boolean isEnded(){
        return current >= source.length();
    }




}
