package net.kapitencraft.scripted.lang.compiler;

import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.token.TokenType;

import java.util.Map;

public class CompareHelper {
    private static final Map<TokenType, Opcode> TYPE_TO_INT_OPCODE = Map.of(
            TokenType.LESSER, Opcode.IF_I_COMP_LT,
            TokenType.LEQUAL, Opcode.IF_I_COMP_LE,
            TokenType.EQUAL, Opcode.IF_I_COMP_EQ,
            TokenType.NEQUAL, Opcode.IF_I_COMP_NE,
            TokenType.GREATER, Opcode.IF_I_COMP_GT,
            TokenType.GEQUAL, Opcode.IF_I_COMP_GE
    );

    public static Opcode getIntCompareOpcode(TokenType type) {
        return TYPE_TO_INT_OPCODE.get(type);
    }

    public static Opcode getIntCompare0Opcode(TokenType type) {
        return Opcode.values()[getIntCompareOpcode(type).ordinal() - 6];
    }

    private static final Map<Opcode, Opcode> INVERT = Map.ofEntries(
            Map.entry(Opcode.IF_A_COMP_EQ, Opcode.IF_A_COMP_NE),
            Map.entry(Opcode.IF_A_COMP_NE, Opcode.IF_A_COMP_EQ),
            Map.entry(Opcode.IF_EQ, Opcode.IF_NE),
            Map.entry(Opcode.IF_NE, Opcode.IF_EQ),
            Map.entry(Opcode.IF_LE, Opcode.IF_GT),
            Map.entry(Opcode.IF_GT, Opcode.IF_LE),
            Map.entry(Opcode.IF_LT, Opcode.IF_GE),
            Map.entry(Opcode.IF_GE, Opcode.IF_LT),
            Map.entry(Opcode.IF_I_COMP_EQ, Opcode.IF_I_COMP_NE),
            Map.entry(Opcode.IF_I_COMP_NE, Opcode.IF_I_COMP_EQ),
            Map.entry(Opcode.IF_I_COMP_GE, Opcode.IF_I_COMP_LT),
            Map.entry(Opcode.IF_I_COMP_LT, Opcode.IF_I_COMP_GE),
            Map.entry(Opcode.IF_I_COMP_GT, Opcode.IF_I_COMP_LE),
            Map.entry(Opcode.IF_I_COMP_LE, Opcode.IF_I_COMP_GT)
    );
    private static final Opcode[] BRANCH_ON_TRUE = {
            Opcode.IF_NE,
            Opcode.IF_GT,
            Opcode.IF_GE
    }, BRANCH_ON_FALSE = {
            Opcode.IF_EQ,
            Opcode.IF_LE,
            Opcode.IF_GE
    };

    public static boolean shouldBranchOnTrue(Opcode code) {
        return contains(BRANCH_ON_TRUE, code);
    }

    public static boolean shouldBranchOnFalse(Opcode opcode) {
        return contains(BRANCH_ON_FALSE, opcode);
    }

    private static boolean contains(Opcode[] values, Opcode target) {
        for (Opcode value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSimpleIntCompare(Opcode code) {
        return code.ordinal() >= Opcode.IF_EQ.ordinal() &&
                code.ordinal() <= Opcode.IF_LE.ordinal();
    }

    public static Opcode invert(Opcode code) {
        return INVERT.get(code);
    }
}
