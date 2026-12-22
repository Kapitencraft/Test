package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;

public class PushByteInstruction extends CodeInstruction {
    private final int value;

    public PushByteInstruction(int value) {
        super(Opcode.BI_PUSH);
        this.value = value;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.addArg(value);
    }

    @Override
    public int length() {
        return 2;
    }
}
