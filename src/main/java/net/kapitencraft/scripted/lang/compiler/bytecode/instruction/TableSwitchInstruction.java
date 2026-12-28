package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;
import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;

public class TableSwitchInstruction extends CodeInstruction {
    private final int minIdx;
    private final int[] offsets;
    private int defaultOffset;

    public TableSwitchInstruction(int minIdx, int[] offsets, int defaultOffset) {
        super(Opcode.TABLE_SWITCH);
        this.minIdx = minIdx;
        this.offsets = offsets;
        this.defaultOffset = defaultOffset;
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        builder.add4bArg(ips.getIp(defaultOffset));
        builder.add4bArg(minIdx);
        builder.add4bArg(minIdx + offsets.length);
        for (int offset : offsets) {
            builder.add4bArg(ips.getIp(offset));
        }
    }

    @Override
    public int length(int startIdx) {
        return 12 + offsets.length * 4;
    }
}
