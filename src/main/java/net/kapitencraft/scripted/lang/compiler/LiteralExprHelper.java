package net.kapitencraft.scripted.lang.compiler;

import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.holder.LiteralHolder;
import net.kapitencraft.scripted.lang.holder.ast.Expr;

public class LiteralExprHelper {

    public static boolean isLiteralAndIntValue(Expr expr, int value) {
        if (!(expr instanceof Expr.Literal literal)) return false;
        LiteralHolder holder = literal.literal.literal();
        return holder.type() == VarTypeManager.INTEGER && ((int) holder.value()) == value;
    }

    public static boolean isLiteralAndAnyIntValue(Expr expr, int... values) {
        if (!(expr instanceof Expr.Literal literal)) return false;
        LiteralHolder holder = literal.literal.literal();
        if (holder.type() != VarTypeManager.INTEGER) return false;
        int holderValue = (int) holder.value();
        for (int value : values) {
            if (holderValue == value) {
                return true;
            }
        }
        return false;
    }
}
