package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;

public interface Instruction {

    void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips);

    default int length(int startIdx) {
        return -1; //return -1 for non-code instructions
    }
}
