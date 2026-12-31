package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantObjRefInfo;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;

public class WithInfoInstruction extends CodeInstruction {
    private final ClassReference owner;
    private final String name, desc;
    private final byte tag;

    public WithInfoInstruction(Opcode opcode, ClassReference owner, String name, String desc, byte tag) {
        super(opcode);
        this.owner = owner;
        this.name = name;
        this.desc = desc;
        this.tag = tag;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.addConstant(ConstantObjRefInfo.create(owner, name, desc, tag));
    }

    @Override
    public int length(int startIdx) {
        return 3;
    }

    @Override
    public String toString() {
        return String.format("WithInfo: %s: %s#%s%s", code(), owner.absoluteName(), name, desc);
    }

    @Override
    public boolean equals(Object obj) {
        return obj == this;
    }
}
