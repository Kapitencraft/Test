package net.kapitencraft.scripted.lang.exe;

import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.attributes.BootstrapMethodsAttributeInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.attributes.LocalVariableTableAttributeInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.*;
import net.kapitencraft.scripted.lang.oop.clazz.generated.RuntimeClass;
import net.kapitencraft.scripted.lang.oop.method.RuntimeCallable;
import net.kapitencraft.tool.Pair;
import org.jetbrains.annotations.Contract;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class Disassembler {

    @SuppressWarnings("StatementWithEmptyBody")
    public static void disassemble(RuntimeCallable methodOwner, RuntimeClass classOwner, String name) {
        System.out.printf("== %s ==\n", name);
        Chunk chunk = methodOwner.getChunk();
        if (chunk == null) {
            System.out.println("<abstract>");
            return;
        }

        byte[] code = chunk.code();
        for (int offset = 0; offset < code.length; offset = disassembleInstruction(code, offset, methodOwner, classOwner)) {
        }
    }

    private static int disassembleInstruction(byte[] code, int offset, RuntimeCallable methodOwner, RuntimeClass classOwner) {
        System.out.printf("%04d ", offset);

        Opcode opcode = Opcode.byId(code[offset] & 255);
        return switch (opcode) {
            case TRACE -> debugTrace(code, offset, classOwner, methodOwner);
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

    private static int classReferenceInstruction(Opcode opcode, byte[] code, int offset, RuntimeClass classOwner) {
        int idx = read2b(code, offset + 1);
        ConstantClassInfo info = classOwner.getConstant(idx);
        System.out.printf("%-16s type=%s\n", opcode, info.getValue());
        return offset + 3;
    }

    private static int casts(Opcode opcode, Chunk chunk, int offset) {
        String value = VirtualMachine.constString(chunk.constants(), offset + 1);
        System.out.printf("%-16s value = %s\n", opcode, value);
        return offset + 3;
    }

    private static int switchInstruction(Opcode opcode, Chunk chunk, int offset) {
        int defaulted = read2b(chunk.code(), offset + 1);
        int size = read2b(chunk.code(), offset + 3);
        System.out.printf("%-16s size=%4d, default=%4d\n", opcode, size, defaulted);
        for (int i = 0; i < size; i++) {
            System.out.printf("\t%4d -> %4d\n",
                    read4b(chunk.code(), offset + 5 + i * 6),
                    read2b(chunk.code(), offset + 9 + i * 6)
            );
        }
        return offset + 5 + size * 6;
    }

    private static int debugTrace(byte[] code, int offset, RuntimeClass classOwner, RuntimeCallable methodOwner) {
        int pos = read2b(code, offset + 1);
        byte[] data = classOwner.<ConstantTraceLocalsInfo>getConstant(pos).data();
        List<String> values = new ArrayList<>();
        for (byte b : data) {
            Pair<String, String> local = local(methodOwner, offset, b);
            values.add(local.first() + ": " + local.second());
        }
        String log = values.stream().collect(Collectors.joining(", ", "[", "]"));
        System.out.printf("%-16s %s\n", "DEBUG_TRACE", log);
        return offset + 3;
    }

    private static Pair<String, String> local(RuntimeCallable owner, int pc, int i) {
        return owner.<LocalVariableTableAttributeInfo>getSingleAttribute("LocalVariableTable").table().get(pc, i);
    }

    private static int newArray(Opcode opcode, Chunk chunk, int offset, RuntimeClass owner) {
        int pos = read2b(chunk.code(), offset + 1);
        String string = Disassembler.constString(owner, pos);
        System.out.printf("%-16s %s\n", opcode, string);
        return offset + 1;
    }

    private static int var(Opcode opcode, byte[] code, int offset, RuntimeCallable owner) {
        int ordinal = code[offset + 1];
        defVar(opcode, offset, ordinal, owner);
        return offset + 2;
    }

    private static int defVar(Opcode opcode, int offset, int ordinal, RuntimeCallable owner) {
        Pair<String, String> pair = local(owner, offset, ordinal);
        System.out.printf("%-16s %4d: \"%s\" -> %s\n", opcode, ordinal, pair.first(), pair.second());
        return offset + 1;
    }

    private static int invoke(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        int id = read2b(code, offset + 1);
        ConstantObjRefInfo constant = owner.getConstant(id);
        String signature = constant.nameAndType.descriptor().value();
        System.out.printf("%-16s %4d:  %s%s\n", opcode, id, constant.clazz.getValue(), signature);
        return offset + 3;
    }

    private static int invokeDynamic(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        int id = read2b(code, offset + 1);
        ConstantInvokeDynamicInfo info = owner.getConstant(id);
        ConstantMethodHandleInfo handle = owner.<BootstrapMethodsAttributeInfo>getSingleAttribute("BootstrapMethods").getHandle(info.getHandleIdx());
        String type = handle.kind() == 5 ? "virtual" : "static";
        System.out.printf("%-16s %4d '%s', capturing %s variable(s), %s\n", opcode, id, handle.obj().asMethodSignature(), info.getCaptureCount(), type);
        return offset + 5;
    }

    private static int fieldOp(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        int id = read2b(code, offset + 1);
        ConstantObjRefInfo constant = owner.getConstant(id);
        System.out.printf("%-16s %4d '%s'\n", opcode, id, constant.nameAndType.name().value());
        return offset + 3;
    }

    private static int staticFieldOp(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        int id = read2b(code, offset + 1);
        ConstantObjRefInfo constant = owner.getConstant(id);
        System.out.printf("%-16s %4d '%s': '%s'\n", opcode, id, constant.clazz.getValue(), constant.nameAndType.name().value());
        return offset + 3;
    }

    private static int stringConstInstruction(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        return constInstruction(opcode, code, offset, owner, Disassembler::constString);
    }

    private static int doubleConstInstruction(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        return constInstruction(opcode, code, offset, owner, Disassembler::constDouble);
    }

    private static int floatConstInstruction(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        return constInstruction(opcode, code, offset, owner, Disassembler::constFloat);
    }

    private static int intConstInstruction(Opcode opcode, byte[] code, int offset, RuntimeClass owner) {
        return constInstruction(opcode, code, offset, owner, Disassembler::constInt);
    }

    private static int constInstruction(Opcode opcode, byte[] code, int offset, RuntimeClass owner, BiFunction<RuntimeClass, Integer, Object> getter) {
        int pos = read2b(code, offset + 1);
        System.out.printf("%-16s %4d '%s'\n", opcode.name(), pos, getter.apply(owner, pos));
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

    //region constants
    public static String constString(RuntimeClass owner, int index) {
        return owner.<ConstantStringInfo>getConstant(index).string().value();
    }

    @Contract(pure = true)
    public static double constDouble(RuntimeClass owner, int index) {
        return owner.<ConstantDoubleInfo>getConstant(index).value();
    }

    public static int constInt(RuntimeClass owner, int index) {
        return owner.<ConstantIntegerInfo>getConstant(index).value();
    }

    public static float constFloat(RuntimeClass owner, int index) {
        return owner.<ConstantFloatInfo>getConstant(index).value();
    }
    //endregion
}
