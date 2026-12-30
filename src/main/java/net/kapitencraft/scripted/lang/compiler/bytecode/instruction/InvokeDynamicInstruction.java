package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantInvokeDynamicInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantMethodHandleInfo;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantObjRefInfo;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;

public class InvokeDynamicInstruction extends CodeInstruction {
    private final ClassReference type;
    private final String methodDescriptor, methodName;
    private final int captureCount;
    private final byte kind; //6 = invoke static, 5 = invoke virtual

    public InvokeDynamicInstruction(ClassReference type, String methodDescriptor, String methodName, int captureCount, int kind) {
        super(Opcode.INVOKE_DYNAMIC);
        this.type = type;
        this.methodDescriptor = methodDescriptor;
        this.methodName = methodName;
        this.captureCount = captureCount;
        this.kind = (byte) kind;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        ConstantObjRefInfo objRefInfo = ConstantObjRefInfo.create(type, methodName, methodDescriptor, (byte) 10);
        builder.addConstant(new ConstantInvokeDynamicInfo(
                objRefInfo.nameAndType,
                builder.addBootstrapMethod(new ConstantMethodHandleInfo(
                        this.kind,
                        objRefInfo
                )),
                captureCount
        ));
        builder.add2bArg(0); //the JVM wants you to add 2b of 0 for some reason
    }

    @Override
    public int length(int startIdx) {
        return 5;
    }
}
