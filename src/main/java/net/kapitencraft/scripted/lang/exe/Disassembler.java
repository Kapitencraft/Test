package net.kapitencraft.scripted.lang.exe;

import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.tool.Pair;

import java.util.Arrays;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class Disassembler {

    @SuppressWarnings("StatementWithEmptyBody")
    public static void disassemble(Chunk chunk, String name) {
        System.out.printf("== %s ==\n", name);
        if (chunk == null) {
            System.out.println("<abstract>");
            return;
        }

        byte[] code = chunk.code();
        for (int offset = 0; offset < code.length; offset = disassembleInstruction(chunk, offset)) {
        }
    }

    private static int disassembleInstruction(Chunk chunk, int offset) {
        System.out.printf("%04d ", offset);

        Opcode opcode = Opcode.byId(chunk.code()[offset]);
        return switch (opcode) {
            case TRACE -> debugTrace(chunk, offset);
            case NOP, POP, POP_2, DUP, DUP_X1, DUP_X2, DUP2, DUP2_X1, DUP2_X2, SWAP,
                 RETURN, I_RETURN, L_RETURN, F_RETURN, D_RETURN, A_RETURN, A_THROW,
                 I_NEGATION, I_ADD, I_SUB, I_MUL, I_DIV, I_REM,
                 L_NEGATION, L_ADD, L_SUB, L_MUL, L_DIV, L_REM,
                 D_NEGATION, D_ADD, D_SUB, D_MUL, D_DIV, D_REM,
                 F_NEGATION, F_ADD, F_SUB, F_MUL, F_DIV, F_REM,
                 NULL,
                 I_M1, I_0, I_1, I_2, I_3, I_4, I_5,
                 L_0, L_1,
                 D_0, D_1,
                 F_0, F_1, F_2,
                 I_AND, L_AND,
                 I_OR, L_OR,
                 I_XOR, L_XOR,
                 I_SH_L, I_SH_R,
                 L_SH_L, L_SH_R,
                 I_USH_R, L_USH_R,
                 ARRAY_LENGTH,
                 I2L, I2F, I2D,
                 L2I, L2F, L2D,
                 F2I, F2L, F2D,
                 D2I, D2L, D2F,
                 I2B, I2C, I2S,
                 MONITOR_ENTER, MONITOR_EXIT,
                 L_CMP, F_CMP_L, F_CMP_G, D_CMP_L, D_CMP_G,
                 IA_STORE, LA_STORE, DA_STORE, CA_STORE, FA_STORE, AA_STORE, BA_STORE, SA_STORE,
                 IA_LOAD, DA_LOAD, CA_LOAD, FA_LOAD, RA_LOAD -> simpleInstruction(opcode, offset);
            case JSR -> jumpSubroutine(opcode, chunk, offset);
            case JSR_W -> jumpSubroutineWide(opcode, chunk, offset);
            case BI_PUSH -> bytePush(opcode, chunk, offset);
            case SI_PUSH -> shortPush(opcode, chunk, offset);
            case LDC -> push(opcode, chunk, offset);
            case LDC_W -> pushWide(opcode, chunk, offset);
            case GOTO, IF_I_COMP_EQ, IF_I_COMP_NE, IF_I_COMP_LT, IF_I_COMP_GE, IF_I_COMP_GT, IF_I_COMP_LE,
                 IF_EQ, IF_NE, IF_LT, IF_GE, IF_GT, IF_LE,
                 IF_NON_NULL, IF_NULL, IF_A_COMP_EQ, IF_A_COMP_NE -> branch(opcode, chunk, offset);
            case GOTO_W -> branchWide(opcode, chunk, offset);
            case I_LOAD, L_LOAD, F_LOAD, D_LOAD, A_LOAD, I_STORE, L_STORE, F_STORE, D_STORE, A_STORE ->
                    var(opcode, chunk, offset);
            case I_LOAD0, L_LOAD0, F_LOAD0, D_LOAD0, A_LOAD0, I_STORE0, L_STORE0, F_STORE0, D_STORE0, A_STORE0 ->
                    defVar(opcode, chunk, offset, 0);
            case I_LOAD1, L_LOAD1, F_LOAD1, D_LOAD1, A_LOAD1, I_STORE1, L_STORE1, F_STORE1, D_STORE1, A_STORE1 ->
                    defVar(opcode, chunk, offset, 1);
            case I_LOAD2, L_LOAD2, F_LOAD2, D_LOAD2, A_LOAD2, I_STORE2, L_STORE2, F_STORE2, D_STORE2, A_STORE2 ->
                    defVar(opcode, chunk, offset, 2);
            case I_LOAD3, L_LOAD3, F_LOAD3, D_LOAD3, A_LOAD3, I_STORE3, L_STORE3, F_STORE3, D_STORE3, A_STORE3 ->
                    defVar(opcode, chunk, offset, 3);
            case NEW -> stringConstInstruction(opcode, chunk, offset);
            case NEW_ARRAY -> newArray(opcode, chunk, offset);
            case MULTI_A_NEW_ARRAY -> multiNewArray(opcode, chunk, offset);
            case INVOKE_STATIC, INVOKE_VIRTUAL, INVOKE_INTERFACE, INVOKE_SPECIAL -> invoke(opcode, chunk, offset);
            case INVOKE_DYNAMIC -> invokeDynamic(opcode, chunk, offset);
            case GET_FIELD, PUT_FIELD -> fieldOp(opcode, chunk, offset);
            case GET_STATIC, PUT_STATIC -> staticFieldOp(opcode, chunk, offset);
            case I_INC -> intIncrement(opcode, chunk, offset);
            case INSTANCEOF, CHECK_CAST -> casts(opcode, chunk, offset);
            case TABLE_SWITCH -> tableSwitch(opcode, chunk, offset);
            case LOOKUP_SWITCH -> lookupSwitch(opcode, chunk, offset);
            //case RA_NEW -> newArray(opcode, chunk, offset);
        };
    }

    private static int jumpSubroutineWide(Opcode opcode, Chunk chunk, int offset) {
        int diff = read4b(chunk.code(), offset + 1);
        System.out.printf("%-16s %s -> %s\n", opcode, offset, offset + diff);
        return offset + 5;
    }

    private static int jumpSubroutine(Opcode opcode, Chunk chunk, int offset) {
        int diff = read2b(chunk.code(), offset + 1);
        System.out.printf("%-16s %s -> %s\n", opcode, offset, offset + diff);
        return offset + 3;
    }

    private static int multiNewArray(Opcode opcode, Chunk chunk, int offset) {
        int id = read2b(chunk.code(), offset + 1);
        String signature = VirtualMachine.constString(chunk.constants(), id);
        int dimensions = chunk.code()[offset + 3];
        System.out.printf("%-16s type=%s, dimensions=%s\n", opcode, signature, dimensions);
        return offset + 4;
    }

    private static int tableSwitch(Opcode opcode, Chunk chunk, int offset) {
        int ipOffset = 4 - offset % 4;
        int defaultIp = read4b(chunk.code(), offset + ipOffset + 1);
        int lowIdx = read4b(chunk.code(), offset + ipOffset + 5);
        int highIdx = read4b(chunk.code(), offset + ipOffset + 9);
        System.out.printf("%-16s low=%4d, high=%4d, default=%4d\n", opcode, lowIdx, highIdx, defaultIp);
        for (int i = 0; i < highIdx - lowIdx + 1; i++) {
            int idx = read4b(chunk.code(), offset + ipOffset + 13 + i * 4);
            System.out.printf("\t%4d: %4d", i, idx);
        }
        return offset + ipOffset + 13 + (highIdx - lowIdx + 1) * 4;
    }

    private static int lookupSwitch(Opcode opcode, Chunk chunk, int offset) {
        int ipOffset = 4 - offset % 4;
        int defaulted = read4b(chunk.code(), offset + ipOffset + 1);
        int size = read4b(chunk.code(), offset + ipOffset + 5);
        System.out.printf("%-16s size=%4d, default=%4d\n", opcode, size, defaulted);
        for (int i = 0; i < size; i++) {
            System.out.printf("\t%4d -> %4d\n",
                    read4b(chunk.code(), offset + ipOffset + 9 + i * 8),
                    read4b(chunk.code(), offset + ipOffset + 13 + i * 8)
            );
        }
        return offset + 5 + size * 6;
    }

    private static int branch(Opcode opcode, Chunk chunk, int offset) {
        int ipOffset = read2b(chunk.code(), offset + 1);
        System.out.printf("%-16s %s -> %s\n", opcode, offset, offset + ipOffset);
        return offset + 3;
    }

    private static int branchWide(Opcode opcode, Chunk chunk, int offset) {
        int ipOffset = read4b(chunk.code(), offset + 1);
        System.out.printf("%-16s %s -> %s\n", opcode, offset, offset + ipOffset);
        return offset + 5;
    }

    private static int pushWide(Opcode opcode, Chunk chunk, int offset) {

        return 0;
    }

    private static int push(Opcode opcode, Chunk chunk, int offset) {
        return 0;
    }

    private static int bytePush(Opcode opcode, Chunk chunk, int offset) {
        int value = chunk.code()[offset + 1];
        System.out.printf("%-16s v=%s\n", opcode, value);
        return offset + 2;
    }

    private static int shortPush(Opcode opcode, Chunk chunk, int offset) {
        int value = chunk.code()[offset + 1] << 8 | chunk.code()[offset + 2];
        System.out.printf("%-16s v=%s\n", opcode, value);
        return offset + 3;
    }

    private static int intIncrement(Opcode opcode, Chunk chunk, int offset) {
        int ordinal = chunk.code()[offset + 1];
        int val = chunk.code()[offset + 2];
        System.out.printf("%-16s idx=%3d, val=%3d\n", opcode, ordinal, val);
        return offset + 3;
    }

    private static int casts(Opcode opcode, Chunk chunk, int offset) {
        String value = VirtualMachine.constString(chunk.constants(), offset + 1);
        System.out.printf("%-16s value = %s\n", opcode, value);
        return offset + 3;
    }

    private static int debugTrace(Chunk chunk, int offset) {
        int pos = read2b(chunk.code(), offset + 1);
        int[] ordinalIds = new int[(chunk.constants()[pos])];
        for (int i = 0; i < ordinalIds.length; i++) {
            ordinalIds[i] = chunk.constants()[pos + i + 1];
        }
        String log = Arrays.stream(ordinalIds).mapToObj(i -> {
            Pair<String, String> local = local(chunk, offset, i);
            return local.first() + ": " + local.second();
        }).collect(Collectors.joining(", ", "[", "]"));
        System.out.printf("%-16s %s\n", "DEBUG_TRACE", log);
        return offset + 3;
    }

    private static Pair<String, String> local(Chunk chunk, int pc, int i) {
        return chunk.localVariableTable().get(pc, i);
    }

    private static int newArray(Opcode opcode, Chunk chunk, int offset) {
        int pos = read2b(chunk.code(), offset + 1);
        String string = VirtualMachine.constString(chunk.constants(), pos);
        System.out.printf("%-16s %s\n", opcode, string);
        return offset + 1;
    }

    private static int var(Opcode opcode, Chunk chunk, int offset) {
        int ordinal = chunk.code()[offset + 1];
        defVar(opcode, chunk, offset, ordinal);
        return offset + 2;
    }

    private static int defVar(Opcode opcode, Chunk chunk, int offset, int ordinal) {
        Pair<String, String> pair = chunk.localVariableTable().get(offset, ordinal);
        System.out.printf("%-16s %4d: \"%s\" -> %s\n", opcode, ordinal, pair.first(), pair.second());
        return offset + 1;
    }

    private static int invoke(Opcode opcode, Chunk chunk, int offset) {
        int id = read2b(chunk.code(), offset + 1);
        String signature = VirtualMachine.constString(chunk.constants(), id);
        System.out.printf("%-16s %4d '%s'\n", opcode, id, signature);
        return offset + 3;
    }

    private static int invokeDynamic(Opcode opcode, Chunk chunk, int offset) {
        int id = read2b(chunk.code(), offset + 1);
        String signature = VirtualMachine.constString(chunk.constants(), id);
        String type = chunk.code()[offset + 4] > 0 ? "virtual" : "static";
        System.out.printf("%-16s %4d '%s', capturing %s variables, %s\n", opcode, id, signature, chunk.code()[offset + 3], type);
        return offset + 5;
    }

    private static int fieldOp(Opcode opcode, Chunk chunk, int offset) {
        int id = read2b(chunk.code(), offset + 1);
        String name = VirtualMachine.constString(chunk.constants(), id);
        System.out.printf("%-16s %4d '%s'\n", opcode, id, name);
        return offset + 3;
    }

    private static int staticFieldOp(Opcode opcode, Chunk chunk, int offset) {
        int id = read2b(chunk.code(), offset + 1);
        String c = VirtualMachine.constString(chunk.constants(), id);
        int nameId = read2b(chunk.code(), offset + 3);
        String name = VirtualMachine.constString(chunk.constants(), nameId);
        System.out.printf("%-16s %4d '%s': '%s'\n", opcode, id, c, name);
        return offset + 5;
    }

    private static int stringConstInstruction(Opcode opcode, Chunk chunk, int offset) {
        return constInstruction(opcode, chunk, offset, VirtualMachine::constString);
    }

    private static int doubleConstInstruction(Opcode opcode, Chunk chunk, int offset) {
        return constInstruction(opcode, chunk, offset, VirtualMachine::constDouble);
    }

    private static int floatConstInstruction(Opcode opcode, Chunk chunk, int offset) {
        return constInstruction(opcode, chunk, offset, VirtualMachine::constFloat);
    }

    private static int intConstInstruction(Opcode opcode, Chunk chunk, int offset) {
        return constInstruction(opcode, chunk, offset, VirtualMachine::constInt);
    }

    private static int constInstruction(Opcode opcode, Chunk chunk, int offset, BiFunction<byte[], Integer, Object> getter) {
        int pos = read2b(chunk.code(), offset + 1);
        System.out.printf("%-16s %4d '%s'\n", opcode.name(), pos, getter.apply(chunk.constants(), pos));
        return offset + 3;
    }

    private static int simpleInstruction(Opcode opcode, int offset) {
        System.out.println(opcode.name());
        return offset + 1;
    }

    private static int read2b(byte[] code, int index) {
        return ((code[index++] & 255) << 8) | (code[index] & 255);
    }

    private static int read4b(byte[] code, int index) {
        return ((((code[index++] & 255) << 8) | (code[index++] & 255) << 8) | (code[index++] & 255) << 8) | (code[index] & 255);
    }
}
