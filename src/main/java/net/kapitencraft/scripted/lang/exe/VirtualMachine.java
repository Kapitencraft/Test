package net.kapitencraft.scripted.lang.exe;

import net.kapitencraft.scripted.lang.exe.lambda.ScriptedCallSite;
import net.kapitencraft.scripted.lang.exe.lambda.ScriptedMethodHandle;
import net.kapitencraft.scripted.lang.exe.natives.NativeClassLoader;
import net.kapitencraft.scripted.lang.func.ScriptedCallable;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.LocalVariableTable;
import net.kapitencraft.scripted.lang.holder.bytecode.attributes.BootstrapMethodsAttributeInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.attributes.CodeAttributeInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.attributes.LineNumberTableAttributeInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.attributes.LocalVariableTableAttributeInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.*;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.oop.clazz.ScriptedClass;
import net.kapitencraft.scripted.lang.oop.clazz.generated.RuntimeClass;
import net.kapitencraft.scripted.lang.oop.clazz.inst.ClassInstance;
import net.kapitencraft.scripted.lang.oop.clazz.inst.DynamicClassInstance;
import net.kapitencraft.scripted.lang.oop.method.RuntimeCallable;
import net.kapitencraft.scripted.lang.tool.Util;
import net.kapitencraft.tool.StringReader;
import org.jetbrains.annotations.Contract;

import java.util.*;

public class VirtualMachine {
    public static DebugType DEBUG = DebugType.NONE;

    public enum DebugType {
        NONE,
        OPERATIONS,
        STACK
    }

    private static final Object[] stack = new Object[1024];
    private static int stackIndex = 0;
    private static final CallFrame[] callStack = new CallFrame[256];
    private static int callStackTop = 0;

    private static CallFrame frame;
    private static byte[] code;
    private static RuntimeClass owner;
    private static int ip = 0;
    private static int stackBottom;

    private static final class CallFrame {
        private final String signature;
        private final RuntimeClass owner;
        private final RuntimeCallable callable;
        private final byte[] code;
        private final int stackBottom;
        private int stackIndex;
        private final Chunk.ExceptionHandler[] handlers;
        private int ip;

        private CallFrame(String signature, RuntimeClass owner, RuntimeCallable callable, int stackBottom) {
            this.signature = signature;
            this.owner = owner;
            this.callable = callable;
            this.stackBottom = stackBottom;
            CodeAttributeInfo code = callable.getSingleAttribute("Code");
            this.code = code.chunk.code();
            this.handlers = code.chunk.handlers();
        }

        @Override
        public String toString() {
            return "Frame[" +
                    "callable=" + callable + ", " +
                    "index=" + stackBottom + ", " +
                    "signature=" + signature + ']';
        }
    }

    private static final Map<Integer, TraceTable> tableData = new HashMap<>();

    private static class TraceTable {
        private final byte[] localIndexes;
        private final List<String[]> entries = new ArrayList<>();
        private final int pc;
        private final LocalVariableTable table;

        private TraceTable(byte[] localIndexes, int pc, LocalVariableTable table) {
            this.localIndexes = localIndexes;
            this.pc = pc;
            this.table = table;
        }

        public void print() {
            List<String>[] values = new List[localIndexes.length];
            for (int i = 0; i < localIndexes.length; i++) {
                List<String> v = values[i] = new ArrayList<>();
                v.add(table.get(pc, localIndexes[i]).first());
            }
            for (String[] entry : entries) {
                for (int i = 0; i < localIndexes.length; i++) {
                    values[i].add(entry[i]);
                }
            }

            record TableRow(int width, List<String> elements) {
                private void appendHeader(StringBuilder builder) {
                    builder.append(String.format("%-" + TableRow.this.width + "s", elements().getFirst()));
                }

                void appendElement(StringBuilder sink, int index) {
                    sink.append(String.format("%-" + TableRow.this.width + "s", elements().get(index + 1)));
                }
            }

            TableRow[] rows = new TableRow[localIndexes.length];
            StringBuilder header = new StringBuilder();
            int totalWidth = 0;
            for (int i = 0; i < rows.length; i++) {
                TableRow row = rows[i] = new TableRow(Util.getLargets(values[i]), values[i]);
                row.appendHeader(header);
                totalWidth += row.width;
                if (i < rows.length - 1) {
                    header.append('|');
                    totalWidth++;
                }
            }
            System.out.println(header);
            System.out.println("-".repeat(totalWidth));
            for (int i = 0; i < entries.size(); i++) {
                StringBuilder line = new StringBuilder();
                for (int j = 0; j < rows.length; j++) {
                    rows[j].appendElement(line, i);
                    if (j < rows.length - 1)
                        line.append('|');
                }
                System.out.println(line);
            }
        }

        public void lookup(int localBottom) {
            String[] elements = new String[localIndexes.length];
            for (int i = 0; i < localIndexes.length; i++) {
                elements[i] = Util.objToString(stack[localBottom + localIndexes[i]]);
            }
            this.entries.add(elements);
        }
    }

    private static int readSignedByte() {
        return code[ip++];
    }

    private static int read2SignedByte() {
        return (readSignedByte() << 8) | readByte();
    }

    private static int readByte() {
        return code[ip++] & 255;
    }

    private static int read2Byte() {
        return (readByte() << 8) | readByte();
    }

    private static int read4b() {
        return (read2Byte() << 16) | read2Byte();
    }

    private static int read4bWithOffset(int i) {
        return ((((((code[ip + i] & 255) << 8) | (code[ip + i + 1] & 255)) << 8) | (code[ip + i + 2] & 255)) << 8) | (frame.code[ip + i + 3] & 255);
    }

    private static int read2ByteWithOffset(int i) {
        return (((code[ip + i] & 255) << 8) | (code[ip + i + 1] & 255));
    }

    public static void runMainMethod(ScriptedClass target, String data, boolean profiling, boolean output) {
        if (!target.hasMethod("main")) return;
        Optional.ofNullable(target.getMethod("main([Lscripted/lang/String;)"))
                .ifPresentOrElse(method -> {
                    if (!method.isStatic()) {
                        System.err.println("Non-static method can not be referenced from a static context");
                        return;
                    }
                    init(new CallFrame(VarTypeManager.getClassName(target) + "main", (RuntimeClass) target, (RuntimeCallable) method, 0));
                    try {
                        Interpreter.start();
                        push(Arrays.stream(data.split(" ")).map(NativeClassLoader::wrapString).toArray());
                        run();
                        if (!tableData.isEmpty()) {

                            for (TraceTable table : tableData.values()) {
                                table.print();
                            }
                        }
                        if (output) {
                            if (profiling)
                                System.out.println("\u001B[32mExecution took " + Interpreter.elapsedNanos() + "ns\u001B[0m");
                            else System.out.println("\u001B[32mExecution finished\u001B[0m");
                        }
                    } finally {
                        callStackTop = 0;
                        stackIndex = 0;
                    }
                }, () -> System.err.printf("could not find executable main method inside class '%s'\n", target.absoluteName()));
    }

    public static void run() {
        func:
        while (ip < code.length) {
            try {
                Opcode o = Opcode.byId(readByte());
                if (DEBUG == DebugType.OPERATIONS) System.out.printf("[DEBUG]:%s%04d Executing %s\n", visualStackSize(), ip - 1, o);
                else if (DEBUG == DebugType.STACK) System.out.printf("[DEBUG]: %15s %s\n", o, getStackSnapshot());
                switch (o) {
                    case NOP -> {
                    } //do literally nothing
                    //region flow-control
                    case POP -> stackIndex--; //pops the highest stack element
                    case POP_2 -> stackIndex -= 2; //pops the 2 highest stack elements
                    case DUP -> stack[stackIndex] = stack[stackIndex++ - 1]; //duplicates the highest stack element
                    case DUP2 -> { //duplicates the 2 highest stack element, retaining order (a, b -> a, b, a, b)
                        stack[stackIndex] = stack[stackIndex++ - 2];
                        stack[stackIndex] = stack[stackIndex++ - 2];
                    }
                    case DUP_X1 -> { //duplicates the highest stack element one element down (a, b -> b, a, b)
                        Object obj = stack[stackIndex - 1]; //get stack top
                        stack[stackIndex - 1] = stack[stackIndex - 2]; //replace stack top with element below
                        stack[stackIndex - 2] = obj; //replace element below with stack top
                        stack[stackIndex++] = obj; //add stack top on top
                    }
                    case DUP_X2 -> { //duplicates the highest stack element 2 elements down (a, b, c -> c, a, b, c)
                        Object obj = stack[stackIndex - 1];
                        stack[stackIndex - 1] = stack[stackIndex - 2];
                        stack[stackIndex - 2] = stack[stackIndex - 3];
                        stack[stackIndex - 3] = obj;
                        stack[stackIndex++] = obj;
                    }
                    case DUP2_X1 -> { //duplicates the highest 2 stack elements one element down (a, b, c -> b, c, a, b, c)
                        Object obj = stack[stackIndex - 2];
                        Object obj1 = stack[stackIndex - 1];
                        stack[stackIndex - 1] = stack[stackIndex - 3];
                        stack[stackIndex - 3] = obj;
                        stack[stackIndex - 2] = obj1;
                        stack[stackIndex++] = obj;
                        stack[stackIndex++] = obj1;
                    }
                    case DUP2_X2 -> { //duplicates the highest 2 stack elements 2 elements down (a, b, c, d -> c, d, a, b, c, d)
                        Object obj = stack[stackIndex - 2];
                        Object obj1 = stack[stackIndex - 1];
                        stack[stackIndex - 2] = stack[stackIndex - 4];
                        stack[stackIndex - 1] = stack[stackIndex - 3];
                        stack[stackIndex - 4] = obj;
                        stack[stackIndex - 3] = obj1;
                        stack[stackIndex++] = obj;
                        stack[stackIndex++] = obj1;
                    }
                    case SWAP -> {
                        Object temp = stack[stackIndex - 1];
                        stack[stackIndex - 1] = stack[stackIndex - 2];
                        stack[stackIndex - 2] = temp;
                    }
                    case GOTO -> {
                        int idx = ip - 1;
                        ip = idx + read2SignedByte();
                    }
                    case RETURN -> {
                        if (--callStackTop > 0) {
                            popCallNoArg();
                        } else
                            break func;
                    }
                    case I_RETURN, L_RETURN, F_RETURN, D_RETURN, A_RETURN -> {
                        if (--callStackTop > 0) {
                            popCall();
                        } else
                            break func;
                    }
                    case IF_A_COMP_EQ -> {
                        if (pop() == pop()) {
                            int offset = read2SignedByte();
                            ip += offset - 3; //relative to the IP of this instruction
                        } else
                            ip += 2;
                    }
                    case IF_A_COMP_NE -> {
                        if (pop() != pop()) {
                            int offset = read2SignedByte();
                            ip += offset - 3; //relative to the IP of this instruction
                        } else
                            ip += 2;
                    }
                    case IF_NULL -> {
                        if (pop() == null) {
                            int offset = read2SignedByte();
                            ip += offset - 3; //relative to the IP of this instruction
                        } else
                            ip += 2;
                    }
                    case IF_NON_NULL -> {
                        if (pop() != null) {
                            int offset = read2SignedByte();
                            ip += offset - 3; //relative to the IP of this instruction
                        } else
                            ip += 2;
                    }
                    case IF_I_COMP_EQ -> {
                        if (((int) pop()) == ((int) pop())) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_I_COMP_NE -> {
                        if (((int) pop()) != ((int) pop())) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_I_COMP_LE -> {
                        //value2 >= value1
                        if (((int) pop()) >= ((int) pop())) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_I_COMP_GE -> {
                        //value2 <= value1
                        if (((int) pop()) <= ((int) pop())) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_I_COMP_LT -> {
                        //value2 > value1
                        if (((int) pop()) > ((int) pop())) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_I_COMP_GT -> {
                        //value2 < valu1
                        if (((int) pop()) < ((int) pop())) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_EQ -> {
                        if (((int) pop()) == 0) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_NE -> {
                        if (((int) pop()) != 0) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_LE -> {
                        if (((int) pop()) <= 0) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_GE -> {
                        if (((int) pop()) >= 0) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_LT -> {
                        if (((int) pop()) < 0) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    case IF_GT -> {
                        if (((int) pop()) > 0) {
                            int offset = read2SignedByte();
                            ip += offset - 3;
                        } else
                            ip += 2;
                    }
                    //endregion
                    case TRACE -> {
                        TraceTable table;
                        if (tableData.containsKey(ip + 2)) {
                            ip += 2;
                            table = tableData.get(ip);
                        } else {
                            table = new TraceTable(readLocals(read2Byte()), ip, frame.owner.<LocalVariableTableAttributeInfo>getSingleAttribute("LocalVariableTable").table());
                            tableData.put(ip, table);
                        }
                        table.lookup(stackBottom);
                    }
                    //region invoke
                    case INVOKE_STATIC -> {
                        ConstantObjRefInfo info = owner.getConstant(read2Byte());
                        ScriptedClass type = info.clazz.parse();
                        if (invokeStaticInitIfNecessary(type, 3)) continue;
                        ScriptedCallable callable = type.getMethod(info.nameAndType.descriptor().value());

                        int length = callable.argTypes().length;
                        if (!callable.isStatic()) length++; //remove callee too
                        int callableStackTop = stackIndex - length;

                        frame.stackIndex = callableStackTop;
                        executeCall(type, callable, info.nameAndType, length, callableStackTop);
                    }
                    case INVOKE_VIRTUAL -> {
                        ConstantObjRefInfo info = owner.getConstant(read2Byte());
                        ScriptedClass type = info.clazz.parse();
                        if (invokeStaticInitIfNecessary(type, 3)) continue;
                        ScriptedCallable referenceCallable = type.getMethod(info.nameAndType.descriptor().value());

                        int length = referenceCallable.argTypes().length + 1; //reference object
                        int stackTop = stackIndex - length;

                        frame.stackIndex = stackTop;
                        Object reference = stack[stackTop];
                        if (reference instanceof ScriptedCallSite(
                                ScriptedMethodHandle handle, RuntimeClass lambdaType, Object[] args
                        )) {
                            StringReader handleSignatureReader = new StringReader(handle.signature());
                            VarTypeManager.flatParse(handleSignatureReader);
                            stackTop++; //don't add the call site to the next frame
                            if (args.length > 0) {
                                //coping over call site arguments below lambda arguments to ensure method references are resolved correctly
                                for (int i = 0; i < args.length; i++) {
                                    stack[stackIndex - i + args.length] = stack[stackIndex - i];
                                }
                                System.arraycopy(args, 0, stack, stackTop, args.length);
                            }
                            ScriptedCallable callable = handle.exe();
                            RuntimeClass owner = lambdaType;
                            if (handle.kind() == 5) {
                                ScriptedClass scriptedClass = ((ClassInstance) args[0]).getType();
                                owner = (RuntimeClass) scriptedClass;
                                ScriptedClass objType = owner.getClassDeclaringMethod(handleSignatureReader.getRemaining());

                                callable = objType.getMethod(handleSignatureReader.getRemaining()); //virtual invoke of the method
                            }
                            pushCall(new CallFrame(handle.signature(), owner, (RuntimeCallable) callable, stackTop));
                            break;
                        }
                        ClassInstance instance = (ClassInstance) reference;
                        String signature = info.nameAndType.descriptor().value();
                        ScriptedClass objType = instance.getType().getClassDeclaringMethod(signature);

                        ScriptedCallable callable = objType.getMethod(signature); //virtual invoke of the method

                        executeCall(objType, callable, info.nameAndType, length, stackTop);
                    }
                    case INVOKE_DYNAMIC -> {
                        ConstantInvokeDynamicInfo dynamicInfo = owner.getConstant(read2Byte());
                        ConstantMethodHandleInfo handleInfo = owner.<BootstrapMethodsAttributeInfo>getSingleAttribute("BootstrapMethods").getHandle(dynamicInfo.getHandleIdx());
                        ConstantObjRefInfo info = handleInfo.obj();
                        ScriptedClass type = info.clazz.parse();
                        if (invokeStaticInitIfNecessary(type, 3)) continue;
                        ScriptedCallable referenceCallable = type.getMethod(dynamicInfo.getNameAndTypeInfo().toSignature());
                        //more like: create dynamic
                        int captureCount = dynamicInfo.getCaptureCount();

                        Object[] captures = new Object[captureCount];
                        if (captureCount > 0) {
                            System.arraycopy(stack, stackIndex - captureCount, captures, 0, captureCount);
                        }
                        stackIndex -= captureCount; //pop all captured variables

                        ScriptedMethodHandle handle = new ScriptedMethodHandle(referenceCallable, info.asMethodSignature(), handleInfo.kind());

                        ip += 2; //skip the 2 0 arguments
                        ScriptedCallSite site = new ScriptedCallSite(handle, (RuntimeClass) type, captures);
                        push(site);
                    }
                    //endregion
                    case INSTANCEOF -> {
                        ConstantClassInfo info = owner.getConstant(read2Byte());
                        ScriptedClass reference = info.parse();
                        ClassInstance value = (ClassInstance) pop();
                        push(reference.isChildOf(value.getType()) ? 1 : 0);
                    }
                    case A_THROW -> {
                        if (!handleException((ClassInstance) pop())) return;
                    }
                    case NEW -> {
                        ConstantClassInfo info = owner.getConstant(read2Byte());
                        ScriptedClass reference = info.parse();
                        push(new DynamicClassInstance(reference));
                    }
                    //region local vars
                    case I_LOAD, L_LOAD, D_LOAD, F_LOAD, A_LOAD -> get(readByte());
                    case I_LOAD0, L_LOAD0, D_LOAD0, F_LOAD0, A_LOAD0 -> get(0);
                    case I_LOAD1, L_LOAD1, D_LOAD1, F_LOAD1, A_LOAD1 -> get(1);
                    case I_LOAD2, L_LOAD2, D_LOAD2, F_LOAD2, A_LOAD2 -> get(2);
                    case I_LOAD3, L_LOAD3, D_LOAD3, F_LOAD3, A_LOAD3 -> get(3);
                    case I_STORE, L_STORE, D_STORE, F_STORE, A_STORE -> assign(readByte());
                    case I_STORE0, L_STORE0, D_STORE0, F_STORE0, A_STORE0 -> assign(0);
                    case I_STORE1, L_STORE1, D_STORE1, F_STORE1, A_STORE1 -> assign(1);
                    case I_STORE2, L_STORE2, D_STORE2, F_STORE2, A_STORE2 -> assign(2);
                    case I_STORE3, L_STORE3, D_STORE3, F_STORE3, A_STORE3 -> assign(3);
                    //endregion
                    //region const
                    case NULL -> push(null);
                    case I_M1 -> push(-1);
                    case I_0, L_0 -> push(0);
                    case I_1, L_1 -> push(1);
                    case I_2 -> push(2);
                    case I_3 -> push(3);
                    case I_4 -> push(4);
                    case I_5 -> push(5);
                    case D_0 -> push(0d);
                    case D_1 -> push(1d);
                    case F_0 -> push(0f);
                    case F_1 -> push(1f);
                    case F_2 -> push(2f);
                    case BI_PUSH -> push(readByte());
                    case SI_PUSH -> push(read2Byte());
                    case LDC -> push(owner.<LoadableCPEntry>getConstant(readByte()).load());
                    case LDC_W, LDC2_W -> push(owner.<LoadableCPEntry>getConstant(read2Byte()).load());
                    //endregion
                    //region algebra
                    case I_INC -> { //index, const
                        int idx = readByte();
                        int val = readByte();
                        stack[stackBottom + idx] = ((int) stack[stackBottom + idx]) + val;
                    }
                    case I_SH_L -> {
                        int val2 = (int) pop();
                        int val1 = (int) pop();
                        push(val1 << val2);
                    }
                    case I_SH_R, I_USH_R -> {
                        int val2 = (int) pop();
                        int val1 = (int) pop();
                        push(val1 >> val2);
                    }
                    case L_SH_L -> {
                        long val2 = (long) pop();
                        long val1 = (long) pop();
                        push(val1 << val2);
                    }
                    case L_SH_R, L_USH_R -> {
                        long val2 = (long) pop();
                        long val1 = (long) pop();
                        push(val1 >> val2);
                    }
                    case I_NEGATION -> push(-(int) pop());
                    case L_NEGATION -> push(-(long) pop());
                    case D_NEGATION -> push(-(double) pop());
                    case F_NEGATION -> push(-(float) pop());
                    case I_AND -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 & value2);
                    }
                    case L_AND -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 & value2);
                    }
                    case I_OR -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 | value2);
                    }
                    case L_OR -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 | value2);
                    }
                    case I_XOR -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 ^ value2);
                    }
                    case L_XOR -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 ^ value2);
                    }
                    case I_REM -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 % value2);
                    }
                    case L_REM -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 % value2);
                    }
                    case D_REM -> {
                        double value2 = (double) pop();
                        double value1 = (double) pop();
                        push(value1 % value2);
                    }
                    case F_REM -> {
                        float value2 = (float) pop();
                        float value1 = (float) pop();
                        push(value1 % value2);
                    }
                    case I_ADD -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 + value2);
                    }
                    case L_ADD -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 + value2);
                    }
                    case D_ADD -> {
                        double value2 = (double) pop();
                        double value1 = (double) pop();
                        push(value1 + value2);
                    }
                    case F_ADD -> {
                        float value2 = (float) pop();
                        float value1 = (float) pop();
                        push(value1 + value2);
                    }
                    case I_DIV -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 / value2);
                    }
                    case L_DIV -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 / value2);
                    }
                    case D_DIV -> {
                        double value2 = (double) pop();
                        double value1 = (double) pop();
                        push(value1 / value2);
                    }
                    case F_DIV -> {
                        float value2 = (float) pop();
                        float value1 = (float) pop();
                        push(value1 / value2);
                    }
                    case I_MUL -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 * value2);
                    }
                    case L_MUL -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 * value2);
                    }
                    case D_MUL -> {
                        double value2 = (double) pop();
                        double value1 = (double) pop();
                        push(value1 * value2);
                    }
                    case F_MUL -> {
                        float value2 = (float) pop();
                        float value1 = (float) pop();
                        push(value1 * value2);
                    }
                    case I_SUB -> {
                        int value2 = (int) pop();
                        int value1 = (int) pop();
                        push(value1 - value2);
                    }
                    case L_SUB -> {
                        long value2 = (long) pop();
                        long value1 = (long) pop();
                        push(value1 - value2);
                    }
                    case D_SUB -> {
                        double value2 = (double) pop();
                        double value1 = (double) pop();
                        push(value1 - value2);
                    }
                    case F_SUB -> {
                        float value2 = (float) pop();
                        float value1 = (float) pop();
                        push(value1 - value2);
                    }
                    //endregion
                    //region array
                    case NEW_ARRAY -> {
                        int length = (int) pop();
                        push(switch (readByte()) {
                            case 4 -> new boolean[length];
                            case 5 -> new char[length];
                            case 6 -> new float[length];
                            case 7 -> new double[length];
                            case 8 -> new byte[length];
                            case 9 -> new short[length];
                            case 10 -> new int[length];
                            case 11 -> new long[length];
                            default -> throw new IllegalArgumentException("unknown array type");
                        });
                    }
                    case A_NEW_ARRAY -> {
                        push(new Object[(int) pop()]);
                        ip += 2; //skip type.
                    }
                    case ARRAY_LENGTH -> push(arrayLength(pop()));
                    case IA_LOAD -> push(((int[]) pop())[(int) pop()]);
                    case DA_LOAD -> push(((double[]) pop())[(int) pop()]);
                    case CA_LOAD -> push(((char[]) pop())[(int) pop()]);
                    case FA_LOAD -> push(((float[]) pop())[(int) pop()]);
                    case RA_LOAD -> push(((Object[]) pop())[(int) pop()]);
                    case IA_STORE -> {
                        int val = (int) pop();
                        int idx = (int) pop();
                        ((int[]) pop())[idx] = val;
                    }
                    case DA_STORE -> {
                        double val = (double) pop();
                        int idx = (int) pop();
                        ((double[]) pop())[idx] = val;
                    }
                    case CA_STORE -> {
                        char val = (char) pop();
                        int idx = (int) pop();
                        ((char[]) pop())[idx] = val;
                    }
                    case FA_STORE -> {
                        float val = (float) pop();
                        int idx = (int) pop();
                        ((float[]) pop())[idx] = val;
                    }
                    case LA_STORE -> {
                        long val = (long) pop();
                        int idx = (int) pop();
                        ((long[]) pop())[idx] = val;
                    }
                    case BA_STORE -> {
                        byte val = (byte) pop();
                        int idx = (int) pop();
                        ((byte[]) pop())[idx] = val;
                    }
                    case SA_STORE -> {
                        short val = (short) pop();
                        int idx = (int) pop();
                        ((short[]) pop())[idx] = val;
                    }
                    case AA_STORE -> {
                        Object val = pop();
                        int idx = (int) pop();
                        ((Object[]) pop())[idx] = val;
                    }
                    //endregion
                    //region compare
                    case F_CMP_G, F_CMP_L -> {
                        float val2 = (float) pop();
                        float val1 = (float) pop();
                        if (val1 == val2) {
                            push(0);
                        } else if (val1 > val2) {
                            push(1);
                        } else if (val1 < val2) {
                            push(-1);
                        }
                    }
                    case D_CMP_G, D_CMP_L -> {
                        double val2 = (double) pop();
                        double val1 = (double) pop();
                        if (val1 == val2) {
                            push(0);
                        } else if (val1 > val2) {
                            push(1);
                        } else if (val1 < val2) {
                            push(-1);
                        }
                    }
                    //endregion
                    //region conversion
                    case I2L -> push((long) (int) pop());
                    case I2F -> push((float) (int) pop());
                    case I2D -> push((double) (int) pop());
                    case L2I -> push((int) (long) pop());
                    case L2F -> push((float) (long) pop());
                    case L2D -> push((double) (long) pop());
                    case F2I -> push((int) (float) pop());
                    case F2L -> push((long) (float) pop());
                    case F2D -> push((double) (float) pop());
                    case D2I -> push((int) (double) pop());
                    case D2L -> push((long) (double) pop());
                    case D2F -> push((float) (double) pop());
                    case I2B -> push((byte) (int) pop());
                    case I2C -> push((char) (int) pop());
                    case I2S -> push((short) (int) pop());
                    //endregion
                    case LOOKUP_SWITCH -> {
                        ip += 4 - ip % 4 + 1; //skip padding

                        int entry = (int) pop();

                        int defaultPos = read4b();
                        int size = read4b();
                        //8 bytes per entry
                        int lLoc = 0;
                        int uLoc = size;
                        int idx = size / 2;
                        while (lLoc < uLoc) {
                            int obj = read4bWithOffset(idx * 8);
                            if (obj == entry) {
                                ip = read4bWithOffset(idx * 8 + 4);
                                if (DEBUG == DebugType.OPERATIONS)
                                    System.out.printf("[DEBUG]:%s     Switch Branch %s\n", visualStackSize(), obj);
                                break;
                            }
                            if (obj < entry)
                                lLoc = idx;
                            else
                                uLoc = idx;
                            idx = lLoc + (uLoc - lLoc) / 2;
                        }
                        if (lLoc >= uLoc) {
                            ip = defaultPos;
                            if (DEBUG == DebugType.OPERATIONS)
                                System.out.printf("[DEBUG]:%s     Default Switch Branch\n", visualStackSize());
                        }
                    }
                    case TABLE_SWITCH -> {

                    }
                    //region object IO
                    case GET_FIELD -> {
                        ClassInstance instance = (ClassInstance) pop();
                        if (invokeStaticInitIfNecessary(instance.getType(), 1)) continue;
                        String name = owner.<ConstantObjRefInfo>getConstant(read2Byte()).nameAndType.name().value();
                        push(instance.getField(name));
                    }
                    case GET_STATIC -> {
                        ConstantObjRefInfo info = owner.getConstant(read2Byte());
                        ScriptedClass scriptedClass = info.clazz.parse();
                        if (invokeStaticInitIfNecessary(scriptedClass, 3)) continue;
                        String field = info.nameAndType.name().value();
                        push(scriptedClass.getStaticField(field));
                    }
                    case PUT_FIELD -> {
                        Object value = pop();
                        ClassInstance instance = (ClassInstance) pop();
                        if (invokeStaticInitIfNecessary(instance.getType(), 1)) continue;
                        String s = owner.<ConstantObjRefInfo>getConstant(read2Byte()).nameAndType.name().value();
                        instance.assignField(s, value);
                    }
                    case PUT_STATIC -> {
                        ConstantObjRefInfo info = owner.getConstant(read2Byte());
                        ScriptedClass scriptedClass = info.clazz.parse();
                        if (invokeStaticInitIfNecessary(scriptedClass, 3)) continue;
                        String field = info.nameAndType.name().value();
                        scriptedClass.setStaticField(field, pop());
                    }
                    //endregion
                    default -> throw new IllegalArgumentException("unknown opcode: " + o);
                }
            } catch (Throwable t) {
                Disassembler.disassemble(frame.callable, frame.owner, "Error: " + frame.signature);
                if (!handleException(createException(VarTypeManager.UNKNOWN_ERROR, t.getMessage())))
                    return;
            }
        }
    }

    private static void executeCall(ScriptedClass owner, ScriptedCallable callable, ConstantNameAndTypeInfo execute, int length, int callableStackTop) {
        if (callable.isNative()) {
            if (DEBUG == DebugType.OPERATIONS)
                System.out.printf("[DEBUG]:%s     calling native: %s\n", visualStackSize(), execute.descriptor().value());
            Object[] args = new Object[length];
            System.arraycopy(stack, callableStackTop, args, 0, length);
            stackIndex = callableStackTop; //reset stack index
            Object object = callable.call(args);
            if (callable.retType().is(VarTypeManager.VOID)) return;
            push(object);
        } else
            pushCall(new CallFrame(execute.descriptor().value(), (RuntimeClass) owner, (RuntimeCallable) callable, callableStackTop));
    }

    private static String getStackSnapshot() {
        StringBuilder builder = new StringBuilder();
        builder.append("[");
        for (int i = stackBottom; i < stackIndex; i++) {
            builder.append(Interpreter.stringify(stack[i]));
            if (i < stackIndex - 1)
                builder.append(", ");
        }
        builder.append("]");
        return builder.toString();
    }

    private static byte[] readLocals(int pos) {
        return owner.<ConstantTraceLocalsInfo>getConstant(pos).data();
    }

    private static final Set<ScriptedClass> initialized = new HashSet<>();

    private static boolean invokeStaticInitIfNecessary(ScriptedClass scriptedClass, int opcodeOffset) {
        if (scriptedClass.isNative() || initialized.contains(scriptedClass)) return false;
        initialized.add(scriptedClass); //add it before so it doesn't create a recursion loop when a static call / get is executed from within the <clinit> method
        ScriptedCallable method = scriptedClass.getMethod("<clinit>()");
        if (method instanceof RuntimeCallable rc) {
            ip -= opcodeOffset; //reset to the last invoked Opcode, to prevent ip corruption
            frame.stackIndex = stackIndex;
            pushCall(new CallFrame(VarTypeManager.getClassName(scriptedClass) + "<clinit>", (RuntimeClass) scriptedClass, rc, stackIndex));
            return true;
        }
        return false;
    }

    public static ClassInstance createException(ClassReference type, String message) {
        DynamicClassInstance instance = new DynamicClassInstance(type.get());
        instance.assignField("msg", message);
        return instance;
    }

    private static ClassInstance createClassCast(ScriptedClass reference1, ClassReference reference2) {
        return createException(VarTypeManager.CLASS_CAST_EXCEPTION, reference1.absoluteName() + " can not be converted to " + reference2.absoluteName());
    }

    /**
     * @param exception the exception thrown
     * @return whether the exception was handled
     */
    public static boolean handleException(ClassInstance exception) {
        ScriptedClass type = exception.getType();
        if (!type.isChildOf(VarTypeManager.THROWABLE.get())) {
            return handleException(createClassCast(type, VarTypeManager.THROWABLE));
        }

        List<String> stackTrace = new ArrayList<>();
        for (int i = callStackTop - 1; i > -1; i--) {
            CallFrame callFrame = callStack[i];
            int lineAt = callFrame.callable.<LineNumberTableAttributeInfo>getSingleAttribute("LineNumberTable").table().getLineAt(callFrame.ip);
            String readableSignature = callFrame.signature.substring(1, callFrame.signature.indexOf('(') == -1 ?
                    callFrame.signature.length() :
                    callFrame.signature.indexOf('(')).replaceAll("[;/]", ".");
            stackTrace.add(
                    String.format("\tat %s(%s.scr:%s)",
                            readableSignature,
                            VarTypeManager.flatParse(new StringReader(callFrame.signature)).name(),
                            lineAt
                    )
            );
        }

        while (callStackTop > 0) {
            int ip = VirtualMachine.ip;
            for (Chunk.ExceptionHandler handler : frame.handlers) {
                if (ip >= handler.startOp() && ip < handler.endOp()) {
                    if (handler.catchType() != 0) {
                        ScriptedClass reference = owner.<ConstantClassInfo>getConstant(handler.catchType()).parse();
                        if (!reference.isParentOf(type)) continue;
                    }
                    push(exception);
                    VirtualMachine.ip = handler.handlerOp();
                    return true;
                }
            }
            popCallNoArg(); //pop call when no possible exception handler could be found
            callStackTop--;
        }
        System.out.printf("Caused by: %s\n", exception.getField("msg"));
        stackTrace.forEach(System.out::println);
        return false;
    }

    private static int arrayLength(Object o) {
        if (o instanceof char[] chars) return chars.length;
        if (o instanceof int[] ints) return ints.length;
        if (o instanceof double[] doubles) return doubles.length;
        if (o instanceof float[] floats) return floats.length;
        if (o instanceof boolean[] booleans) return booleans.length;
        return ((Object[]) o).length;
    }

    private static void get(int i) {
        push(stack[stackBottom + i]);
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     GET: %s (%s)\n", visualStackSize(), i, frame.callable.<LocalVariableTableAttributeInfo>getSingleAttribute("LocalVariableTable").table().get(ip, i).first());
    }

    private static void assign(int i) {
        stack[stackBottom + i] = pop();
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     ASSIGN: %s (%s)\n", visualStackSize(), i, frame.callable.<LocalVariableTableAttributeInfo>getSingleAttribute("LocalVariableTable").table().get(ip, i).first());
    }

    //region flow-control
    private static void popCall() {
        Object o = pop();
        frame = callStack[callStackTop - 1];
        ip = frame.ip;
        stackIndex = frame.stackIndex;
        push(o);
        code = frame.code;
        owner = frame.owner;
        stackBottom = frame.stackBottom;
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     POP_CALL (@%3d): stackIndex=%3d\n", visualStackSize(), callStackTop, stackIndex);
    }

    private static void popCallNoArg() {
        frame = callStack[callStackTop - 1];
        stackIndex = frame.stackIndex;
        ip = frame.ip;
        code = frame.code;
        owner = frame.owner;
        stackBottom = frame.stackBottom;
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     POP_CALL_NO_ARG (@%3d): stackIndex=%3d\n", visualStackSize(), callStackTop, stackIndex);
    }

    private static void init(CallFrame callFrame) {
        callStackTop = 0;
        frame = callStack[callStackTop++] = callFrame;
        ip = callFrame.ip;
        code = callFrame.code;
        owner = callFrame.owner;
    }

    private static void pushCall(CallFrame callFrame) {
        frame.ip = ip; //update IP before pushing
        frame = callStack[callStackTop++] = callFrame;
        ip = callFrame.ip;
        code = callFrame.code;
        owner = callFrame.owner;
        stackBottom = callFrame.stackBottom;
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     PUSH_CALL (@%3d): stackIndex=%3d, name=%s\n", visualStackSize(), callStackTop - 1, callFrame.stackBottom, callFrame.signature);
    }

    private static void push(Object o) {
        stack[stackIndex++] = o;
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     PUSH (@%3d): %s\n", visualStackSize(), stackIndex - 1, Util.objToString(o));
    }

    @Contract()
    private static Object pop() {
        if (DEBUG == DebugType.OPERATIONS)
            System.out.printf("[DEBUG]:%s     POP  (@%3d): %s\n", visualStackSize(), stackIndex - 1, Util.objToString(stack[stackIndex - 1]));
        return stack[--stackIndex];
    }
    //endregion

    private static String visualStackSize() {
        return "\t".repeat(callStackTop - 1);
    }
}