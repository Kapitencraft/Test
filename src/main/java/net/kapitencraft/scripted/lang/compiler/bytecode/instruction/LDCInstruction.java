package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.LoadableCPEntry;

public class LDCInstruction extends CodeInstruction {
    private final LoadableCPEntry value;

    public LDCInstruction(LoadableCPEntry value) {
        super(Opcode.LDC);
        this.value = value;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.addShortConstant(value);
    }

    @Override
    public int length(int startIdx) {
        return 2;
    }
}
