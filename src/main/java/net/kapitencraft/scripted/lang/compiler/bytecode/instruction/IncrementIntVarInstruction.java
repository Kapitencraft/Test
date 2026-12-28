package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;

public class IncrementIntVarInstruction extends CodeInstruction {
    private final int ordinal, val;

    public IncrementIntVarInstruction(int ordinal, int i) {
        super(Opcode.I_INC);
        this.ordinal = ordinal;
        this.val = i;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.addArg(ordinal);
        builder.addArg(val);
    }

    @Override
    public int length(int startIdx) {
        return 3;
    }

    @Override
    public boolean equals(Object obj) {
        return false;
    }
}
