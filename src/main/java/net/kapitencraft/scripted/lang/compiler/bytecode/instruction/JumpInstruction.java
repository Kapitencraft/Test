package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;

public class JumpInstruction extends CodeInstruction implements JumpableInstruction {
    private int index = -1;

    public JumpInstruction(Opcode opcode) {
        super(opcode);
    }

    public void setTarget(int index) {
        this.index = index;
    }

    @Override
    public int getTarget() {
        return index;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        //index is into instruction array, not bytecode array
        //index is relative to this jump instruction
        builder.add2bArg(ips.getIp(this.index) - ips.getIp(index));
    }

    @Override
    public int length(int startIdx) {
        return 3;
    }

    @Override
    public String toString() {
        return "JumpInstruction{" + super.toString() + ", target = " + index + "}";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof JumpInstruction ji && ji.code() == this.code() && ji.index == this.index;
    }
}
