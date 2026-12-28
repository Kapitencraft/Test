package net.kapitencraft.scripted.lang.compiler.bytecode.instruction.constant;

import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.CodeInstruction;

public class IntegerConstantInstruction extends CodeInstruction {
    private final int value;

    public IntegerConstantInstruction(int value) {
        super(Opcode.LDC);
        this.value = value;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        builder.addIntConstant(value);
    }

    @Override
    public int length(int startIdx) {
        return 2;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object obj) {
        return false;
    }
}
