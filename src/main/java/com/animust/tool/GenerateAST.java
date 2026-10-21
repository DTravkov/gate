package com.animust.tool;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

public class GenerateAST {

    public static void main(String[] args) throws IOException{

        // ! Expressions
        defineAst("./src/main/java/com/animust/gate", "Expr", Arrays.asList(
                "Binary   : Expr left, Token operator, Expr right",
                "Call     : Expr callee, Token paren, List<Expr> arguments",
                "Lambda   : List<Token> params, List<Stmt> body",
                "Get      : Expr object, Token name",
                "Set      : Expr object, Token name, Expr value",
                "Super    : Token keyword, Token method",
                "This     : Token keyword",
                "Grouping : Expr expression",
                "Literal  : Object value",
                "Logical  : Expr left, Token operator, Expr right",
                "Unary    : Token operator, Expr right",
                "Assign   : Token name, Expr value",
                "Variable : Token name",
                "Ternary  : Expr condition, Expr trueExpr, Expr falseExpr",
                "Vector     : Token bracket, List<Expr> elements"
        ));


        // ! Statements
        defineAst("./src/main/java/com/animust/gate","Stmt", Arrays.asList(
                "Expression : Expr expression",
                "Function   : Token name, List<Token> params, List<Stmt> body, FunctionType type",
                "Class      : Token name, Expr.Variable superclass, List<Stmt.Function> methods",
                "Return : Token keyword, Expr value",
                "Var : Token name, Expr initializer",
                "Block : List<Stmt> statements",
                "While : Expr condition, Stmt body",
                "For : Expr condition, Stmt body",
                "If : Expr condition, Stmt thenBranch, Stmt elseBranch",
                "Break : Token breakToken"
        ));
    }

    private static void defineAst(
            String outputDir, String baseName, List<String> types)
            throws IOException{
        String path = outputDir + "/" + baseName + ".java";
        PrintWriter writer = new PrintWriter(path, "UTF-8");

        writer.println("package com.animust.gate;");
        writer.println();
        writer.println("import java.util.List;");
        writer.println();
        writer.println("abstract class " + baseName + " {");

        defineVisitor(writer, baseName, types);

        for(String type : types){
            String className = type.split(":")[0].trim();
            String fields = type.split(":")[1].trim();
            defineType(writer, baseName, className, fields);
        }

        writer.println();
        writer.println("  abstract <R> R accept(Visitor<R> visitor);");

        writer.println("}");
        writer.close();
    }



    private static void defineType(
            PrintWriter writer,
            String baseName,
            String className,
            String fields
    ) {
        writer.println("    static class " + className + " extends " + baseName + " {");

        writer.println("        " + className + "(" + fields +  ") {");

        String[] fieldList = fields.split(", ");
        for(String f : fieldList){
            String name = f.split(" ")[1];
            writer.println("            this." + name + " = " + name + ";");
        }

        writer.println("        }");

        writer.println();
        writer.println("    @Override");
        writer.println("    <R> R accept(Visitor<R> visitor) {");
        writer.println("      return visitor.visit" +
                className + baseName + "(this);");
        writer.println("    }");

        for(String f : fieldList){
            writer.println("        final " + f + ";");
        }
        writer.println("    }");
        writer.println();
    }

    private static void defineVisitor(
            PrintWriter writer, String baseName, List<String> types) {
        writer.println("  interface Visitor<R> {");

        for (String type : types) {
            String typeName = type.split(":")[0].trim();
            writer.println("    R visit" + typeName + baseName + "(" +
                    typeName + " " + baseName.toLowerCase() + ");");
        }

        writer.println("  }");
    }
}
