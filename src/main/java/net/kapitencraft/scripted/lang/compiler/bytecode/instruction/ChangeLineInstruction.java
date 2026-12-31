package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import org.jetbrains.annotations.NotNull;

public record ChangeLineInstruction(int line) implements Instruction {

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        builder.changeLineIfNecessary(line);
    }

    @Override
    public @NotNull String toString() {
        return String.format("-> %4d", line);
    }
}
