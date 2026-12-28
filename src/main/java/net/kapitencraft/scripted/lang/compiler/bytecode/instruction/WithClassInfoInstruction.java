package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantClassInfo;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;

public class WithClassInfoInstruction extends CodeInstruction {
    private final ClassReference owner;

    public WithClassInfoInstruction(Opcode opcode, ClassReference owner) {
        super(opcode);
        this.owner = owner;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.addConstant(ConstantClassInfo.create(owner));
    }

    @Override
    public int length(int startIdx) {
        return 3;
    }
}
