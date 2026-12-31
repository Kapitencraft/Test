package net.kapitencraft.scripted.lang.compiler.ast_optimize.impl;

import net.kapitencraft.scripted.lang.compiler.LiteralExprHelper;
import net.kapitencraft.scripted.lang.compiler.ast_optimize.StmtASTOptimization;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.holder.LiteralHolder;
import net.kapitencraft.scripted.lang.holder.ast.Expr;
import net.kapitencraft.scripted.lang.holder.ast.Stmt;
import net.kapitencraft.scripted.lang.holder.token.Token;
import net.kapitencraft.scripted.lang.holder.token.TokenType;

public class SumMergeOptimization extends StmtASTOptimization {
    private static final Token DIV_OPERATOR = new Token(TokenType.DIV, "/", LiteralHolder.EMPTY, -1, -1);
    private static final Token ADD_OPERATOR = new Token(TokenType.ADD, "+", LiteralHolder.EMPTY, -1, -1);
    private static final Token MUL_OPERATOR = new Token(TokenType.MUL, "*", LiteralHolder.EMPTY, -1, -1);

    //int sum = 0;
    //for (int i = 0; i <= n; i++) {
    //  sum += i;
    //}
    //->
    //sum = n * (n + 1) / 2

    //int sum = 0;
    //for (int i = 0; i <= n; i++) {
    //  sum += i ** 2;
    //}
    //->
    //sum = n * (n + 1) * (2n + 1) / 6
    @Override
    public Stmt visitForStmt(Stmt.For stmt) {
        Stmt body = stmt.body;
        if (body instanceof Stmt.Block block) {
            if (block.statements.size() == 2) //can't ignore the `ClearLocals` call afterwards
                body = block.statements.getFirst();
            else
                return super.visitForStmt(stmt);
        }
        if (stmt.init instanceof Stmt.VarDecl varDecl &&
                LiteralExprHelper.isLiteralAndAnyIntValue(varDecl.initializer, 0, 1)
        ) {
            int iteratorVarIndex = varDecl.localId;

            if (stmt.condition instanceof Expr.Binary condition &&
                    condition.operator.type() == TokenType.LEQUAL &&
                    condition.left instanceof Expr.SingleIdentifier sIL &&
                    sIL.type == null && sIL.ordinal == iteratorVarIndex
            ) {
                Expr end = condition.right; //upper limit
                if (stmt.increment instanceof Expr.IdentifierSpecialAssign assign &&
                        assign.type == null && assign.ordinal == iteratorVarIndex &&
                        assign.assignType.type() == TokenType.GROW
                ) {
                    if (body instanceof Stmt.Expression expression &&
                            expression.expression instanceof Expr.IdentifierAssign identifierAssign &&
                            identifierAssign.fieldOwner == null &&
                            identifierAssign.type.type() == TokenType.ADD_ASSIGN
                    ) {
                        if (identifierAssign.value instanceof Expr.SingleIdentifier sI &&
                                sI.type == null && sI.ordinal == iteratorVarIndex
                        ) {
                            //sum += i

                            //(n + 1)
                            Expr.Binary add1 = makeBinary(end, ADD_OPERATOR, createNumber(1));

                            //n *
                            Expr.Binary mul1 = makeBinary(end, MUL_OPERATOR, add1);

                            //n * (n + 1) / 2
                            identifierAssign.value = makeBinary(mul1, DIV_OPERATOR, createNumber(2));
                            return body; //updated the value with object references
                        }
                        if (identifierAssign.value instanceof Expr.Binary binary) {
                            if (binary.left instanceof Expr.SingleIdentifier var &&
                                    var.type == null && var.ordinal == iteratorVarIndex &&
                                    ((
                                            binary.operator.type() == TokenType.POW && //i ** 2
                                                    LiteralExprHelper.isLiteralAndIntValue(binary.right, 2)
                                    ) || (
                                            binary.operator.type() == TokenType.MUL && //i * i
                                                    binary.right instanceof Expr.SingleIdentifier var1 &&
                                                    var1.type == null && var1.ordinal == iteratorVarIndex
                                    ))
                            ) {
                                //sum = n * (n + 1) * (2n + 1) / 6

                                //(n + 1) TODO copy expressions in order to preserve identity
                                Expr.Binary add1 = makeBinary(end, ADD_OPERATOR, createNumber(1));

                                //n * (n + 1)
                                Expr.Binary mul1 = makeBinary(end, MUL_OPERATOR, add1);

                                // 2n
                                Expr.Binary mul3 = makeBinary(createNumber(2), MUL_OPERATOR, end);

                                // 2n + 1
                                Expr.Binary add2 = makeBinary(mul3, ADD_OPERATOR, createNumber(1));

                                //n * (n + 1) * (2n + 1)
                                Expr.Binary mul2 = makeBinary(mul1, MUL_OPERATOR, add2);

                                //n * (n + 1) * (2n + 1) / 6
                                identifierAssign.value = makeBinary(mul2, DIV_OPERATOR, createNumber(6));
                                return body;
                            }
                        }
                    }
                }
            }
        }
        return super.visitForStmt(stmt);
    }

    private Expr.Binary makeBinary(Expr left, Token operator, Expr right) {
        Expr.Binary div1 = new Expr.Binary();
        div1.left = left;
        div1.operator = operator;
        div1.right = right;
        div1.retType = VarTypeManager.INTEGER.reference();
        div1.executor = VarTypeManager.INTEGER.reference();
        return div1;
    }
}