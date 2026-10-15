//package com.animust.gate;
//
//
//public class RPNVisitor implements Expr.Visitor<String> {
//
//    void main(){
//        this.print(testExpr);
//    }
//
//    private static Expr first = new Expr.Grouping(
//            new Expr.Binary(new Expr.Literal(1),
//                    new Token(TokenType.PLUS,"+", null,1),
//                    new Expr.Literal(2))
//    );
//
//    private static Expr second = new Expr.Grouping(
//            new Expr.Binary(new Expr.Literal(4),
//            new Token(TokenType.MINUS,"-", null,1),
//                    new Expr.Literal(3))
//                            );
//
//
//    private static Expr testExpr = new Expr.Binary(
//      first,
//      new Token(TokenType.STAR, "*", null, 1),
//      second
//    );
//
//
//    @Override
//    public String visitBinaryExpr(Expr.Binary expr) {
//        return evaluateRPN(expr.operator.lexeme, expr.left, expr.right);
//    }
//
//    @Override
//    public String visitGroupingExpr(Expr.Grouping expr) {
//        return evaluateRPN(null, expr.expression);
//    }
//
//    @Override
//    public String visitLiteralExpr(Expr.Literal expr) {
//        return expr.value.toString();
//    }
//
//    @Override
//    public String visitUnaryExpr(Expr.Unary expr) {
//        return evaluateRPN(expr.operator.lexeme, expr.right);
//    }
//
//    @Override
//    public String visitAssignExpr(Expr.Assign expr) {
//        return "";
//    }
//
//    @Override
//    public String visitVariableExpr(Expr.Variable expr) {
//        throw new RuntimeException("not implemented");
////        return "";
//    }
//
//    public void print(Expr expr){
//        IO.println(expr.accept(this));
//    }
//
//    private String evaluateRPN(String operator, Expr... exprs){
//        StringBuilder res = new StringBuilder();
//
//        for(Expr expr : exprs){
//            res.append(expr.accept(this));
//            res.append(" ");
//        }
//        if(operator != null){
//            res.append(operator);
//        }
//
//        return res.toString();
//    }
//}
