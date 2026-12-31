package net.kapitencraft.scripted.lang.exe;

public enum Opcode {
    //constants
    NOP,
    NULL(1),
    I_M1(1), I_0(1), I_1(1), I_2(1), I_3(1), I_4(1), I_5(1),
    L_0(1), L_1(1),
    F_0(1), F_1(1), F_2(1),
    D_0(1), D_1(1),
    BI_PUSH(), SI_PUSH(), LDC(), LDC_W(), LDC2_W(),
    //loads
    I_LOAD(1), L_LOAD(1), F_LOAD(1), D_LOAD(1), A_LOAD(1),
    I_LOAD0(1), I_LOAD1(1), I_LOAD2(1), I_LOAD3(1),
    L_LOAD0(1), L_LOAD1(1), L_LOAD2(1), L_LOAD3(1),
    F_LOAD0(1), F_LOAD1(1), F_LOAD2(1), F_LOAD3(1),
    D_LOAD0(1), D_LOAD1(1), D_LOAD2(1), D_LOAD3(1),
    A_LOAD0(1), A_LOAD1(1), A_LOAD2(1), A_LOAD3(1),
    IA_LOAD(-1), LA_LOAD(-1), FA_LOAD(-1), DA_LOAD(-1), AA_LOAD(-1), BA_LOAD(-1), CA_LOAD(-1), SA_LOAD(-1),
    //stores
    I_STORE(false, -1), L_STORE(false, -1), F_STORE(false, -1), D_STORE(false, -1), A_STORE(false, -1),
    I_STORE0(false, -1), I_STORE1(false, -1), I_STORE2(false, -1), I_STORE3(false, -1),
    L_STORE0(false, -1), L_STORE1(false, -1), L_STORE2(false, -1), L_STORE3(false, -1),
    F_STORE0(false, -1), F_STORE1(false, -1), F_STORE2(false, -1), F_STORE3(false, -1),
    D_STORE0(false, -1), D_STORE1(false, -1), D_STORE2(false, -1), D_STORE3(false, -1),
    A_STORE0(false, -1), A_STORE1(false, -1), A_STORE2(false, -1), A_STORE3(false, -1),
    IA_STORE(false, -3), LA_STORE(false, -3), FA_STORE(false, -3), DA_STORE(false, -3),
    AA_STORE(false, -3), BA_STORE(false, -3), CA_STORE(false, -3), SA_STORE(false, -3),
    //stack
    POP(-1), POP_2(-1),
    DUP(1), DUP_X1(1), DUP_X2(1), DUP2(2),
    DUP2_X1(2), DUP2_X2(2),
    SWAP,
    //math
    I_ADD(-1), L_ADD(-1), F_ADD(-1), D_ADD(-1),
    I_SUB(-1), L_SUB(-1), F_SUB(-1), D_SUB(-1),
    I_MUL(-1), L_MUL(-1), F_MUL(-1), D_MUL(-1),
    I_DIV(-1), L_DIV(-1), F_DIV(-1), D_DIV(-1),
    I_REM(-1), L_REM(-1), F_REM(-1), D_REM(-1),
    I_NEGATION, L_NEGATION, F_NEGATION, D_NEGATION,
    I_SH_L(-1), L_SH_L(-1),
    I_SH_R(-1), L_SH_R(-1),
    I_USH_R(-1), L_USH_R(-1),
    I_AND(-1), L_AND(-1),
    I_OR(-1), L_OR(-1),
    I_XOR(-1), L_XOR(-1),
    I_INC,
    //conversions
    I2L, I2F, I2D,
    L2I, L2F, L2D,
    F2I, F2L, F2D,
    D2I, D2L, D2F,
    I2B, I2C, I2S,
    //comparisons
    L_CMP,
    F_CMP_L, F_CMP_G,
    D_CMP_L, D_CMP_G,
    IF_EQ(false), IF_NE(false), IF_LT(false), IF_GE(false), IF_GT(false), IF_LE(false),
    IF_I_COMP_EQ(false, -2), IF_I_COMP_NE(false, -2), IF_I_COMP_LT(false, -2), IF_I_COMP_GE(false, -2), IF_I_COMP_GT(false, -2), IF_I_COMP_LE(false, -2),
    IF_A_COMP_EQ(false, -2), IF_A_COMP_NE(false, -2),
    //control
    GOTO(false), JSR, RET,
    TABLE_SWITCH(false), LOOKUP_SWITCH(false),
    I_RETURN, L_RETURN, F_RETURN, D_RETURN, A_RETURN, RETURN,
    //references
    GET_STATIC(false, 1), PUT_STATIC(false, -1),
    GET_FIELD, PUT_FIELD(false, -2),
    INVOKE_VIRTUAL(false, -1), INVOKE_SPECIAL(false, -1),
    INVOKE_STATIC(false, -1), INVOKE_INTERFACE(false, -1),
    INVOKE_DYNAMIC(false, -1), //used to create method handles for lambda methods
    NEW(false, 1), NEW_ARRAY(false, 1), A_NEW_ARRAY(false, 1),
    ARRAY_LENGTH(-1),
    A_THROW,
    CHECK_CAST,
    INSTANCEOF,
    MONITOR_ENTER, MONITOR_EXIT,
    //extended
    WIDE,
    MULTI_A_NEW_ARRAY,
    IF_NULL, IF_NON_NULL,
    GOTO_W, JSR_W,
    TRACE;

    /**
     * determines whether the given Opcode is pure. pure operations are free of side effects, like changing class attributes
     */
    private final boolean pure;
    private final int stackChange;

    Opcode(boolean pure, int stackChange) {
        this.pure = pure;
        this.stackChange = stackChange;
    }

    Opcode(boolean pure) {
        this(pure, 0);
    }

    Opcode(int stackChange) {
        this(true, stackChange);
    }

    Opcode() {
        this(0);
    }

    public static Opcode byId(int offset) {
        return values()[offset];
    }

    public boolean isPure() {
        return pure;
    }

    public int getStackChange() {
        return stackChange;
    }

    public static boolean isAnyReturnOpcode(Opcode opcode) {
        return opcode == RETURN || isReturnArgOpcode(opcode);
    }

    public static boolean isReturnArgOpcode(Opcode opcode) {
        int ordinal = opcode.ordinal();
        return ordinal >= 172 && ordinal <= 176;
    }

    public static boolean isLoadOpcode(Opcode opcode) {
        int ordinal = opcode.ordinal();
        return ordinal >= 21 && ordinal <= 25;
    }
}
