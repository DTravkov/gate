package com.animust.gate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import com.animust.gate.Scanner;

import static com.animust.gate.Flags.*;
import static com.animust.gate.TokenType.*;

public class Gate {
    private static final Interpreter interpreter = new Interpreter();

    static List<Flag> flags = new ArrayList<>();
    static boolean hadRuntimeError = false;
    static boolean hadError = false;

    static void error(int line, String message){
        report(line, "", message);
    }

    static void error(Token token, String message){
        if(token.type == EOF){
            report(token.line, " at end", message);
        }else{
            report(token.line, " at '" + token.lexeme + "'", message);
        }

    }

    static void runtimeError(RuntimeError error){
        System.err.println(error.getMessage() + " '" + error.token.lexeme +"' " +
                " [line " + error.token.line + "]");
        hadRuntimeError = true;
    }

    static void cliError(String message){
        System.err.println(message);
        hadError = true;
    }


    private static void report(int line, String where, String message){
        System.err.println(String.format("(Line: %s) Error %s: %s", line, where, message));
        hadError = true;
    }


    void main(String[] args) throws IOException {
        String path = parsePath(args);
        flags = parseFlags(args);
        if(path != null){
            runFile(path);
        }
        else{
            runRepl();
        }


        System.exit(0);
    }

    private static String parsePath(String[] arguments){
        List<String> paths = new ArrayList<>();

        for(String argument : arguments){
            if(!isFlag(argument)) paths.add(argument);
        }

        if(paths.size() > 1){
            cliError("Path argument must be unique. Found: " + paths.size());
        }

        return paths.isEmpty() ? null : paths.getFirst();
    }

    private static List<Flag> parseFlags(String[] arguments){
        List<Flag> list = new ArrayList<>();
        StringBuilder unrecognized = new StringBuilder();

        for (String argument : arguments) {
            if (!isFlag(argument)) continue;

            Flag flag = Flags.of(argument);
            if (flag != null) {
                list.add(flag);
            } else {
                unrecognized.append(argument);
                unrecognized.append(", ");
            }
        }

        if(!unrecognized.isEmpty()){
            unrecognized.delete(unrecognized.length() - 2, unrecognized.length());
            cliError("Unrecognized flags found : " + unrecognized);
        }

        return List.copyOf(list);
    }

    private static boolean isFlag(String argument){
        return argument.startsWith("--") || argument.startsWith("-");
    }

    void runFile(String path) throws IOException {
        byte[] bytes = Files.readAllBytes(Path.of(path));
        run(new String(bytes, Charset.defaultCharset()));

        if (hadError) System.exit(65);
        if (hadRuntimeError) System.exit(70);

    }

    void runRepl() throws IOException {
        InputStreamReader stdin = new InputStreamReader(System.in);
        BufferedReader breader = new BufferedReader(stdin);
        while (true) {
            IO.print("> ");
            String input = breader.readLine();

            if (input == null || input.equals("q()") || input.equals("quit()")) {
                break;
            }


            run(input);

            hadError = false;

        }

        System.exit(0);

    }

    // TODO Implement flags for each component of the interpreter
    void run(String code) {
        Scanner scanner = new Scanner(code);
        List<Token> tokens = scanner.scanTokens();
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        if (hadError) return;

        Resolver resolver = new Resolver(interpreter);
        resolver.resolve(statements);

        if (hadError) return;

        interpreter.interpret(statements);
    }


}
