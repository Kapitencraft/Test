package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.compiler.bytecode.ByteCodeBuilder;

import java.util.List;

public class LookupSwitchInstruction extends CodeInstruction implements JumpableInstruction {
    private final int size;
    private int target;
    private final List<Entry> entries;

    public LookupSwitchInstruction(int size, List<Entry> entries) {
        super(Opcode.LOOKUP_SWITCH);
        this.size = size;
        this.entries = entries;
    }

    @Override
    public void setTarget(int target) {
        this.target = target;
    }

    @Override
    public int getTarget() {
        return target;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    public static final class Entry {
        private final int id;
        private int idx;

        public Entry(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public int idx() {
            return idx;
        }

        public void setIdx(int idx) {
            this.idx = idx;
        }
    }

    @Override
    public void save(int index, Chunk.Builder builder, ByteCodeBuilder.IpContainer ips) {
        super.save(index, builder, ips);
        int ipOffset = 4 - ips.getIp(index) % 4;
        for (int i = 0; i < ipOffset; i++) {
            builder.addArg(0); //padding
        }
        builder.add4bArg(ips.getIp(target));
        builder.add4bArg(size);
        for (Entry entry : entries) {
            builder.add4bArg(entry.id);
            builder.add4bArg(ips.getIp(entry.idx));
        }
    }

    @Override
    public int length(int startIdx) {
        int ipOffset = 4 - startIdx % 4;
        return ipOffset + 9 + entries.size() * 8;
    }

    @Override
    public boolean equals(Object obj) {
        return false;
    }
}
