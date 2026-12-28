package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;

public class NewArrayInstruction extends CodeInstruction {
    private final int type;

    public NewArrayInstruction(int type) {
        super(Opcode.NEW_ARRAY);
        this.type = type;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.addArg(type);
    }

    @Override
    public int length(int startIdx) {
        return 2;
    }
}
