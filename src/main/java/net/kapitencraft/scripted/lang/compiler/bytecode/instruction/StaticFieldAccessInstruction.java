package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;

public class StaticFieldAccessInstruction extends CodeInstruction {
    private final String className, fieldName;

    public StaticFieldAccessInstruction(Opcode opcode, String className, String fieldName) {
        super(opcode);
        this.className = className;
        this.fieldName = fieldName;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.injectString(className);
        builder.injectString(fieldName);
    }

    @Override
    public int length(int startIdx) {
        return 5;
    }

    @Override
    public String toString() {
        return "StaticFieldAccess{" + super.toString() + ", className = " + className + ", fieldName = " + fieldName + "}";
    }

    @Override
    public boolean equals(Object obj) {
        return false;
    }
}
