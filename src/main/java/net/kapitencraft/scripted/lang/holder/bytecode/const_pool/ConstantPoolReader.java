package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

public class ConstantPoolReader {
    private final ConstantPoolEntry.Baked[] entries;
    private int idx;

    public ConstantPoolReader(int size) {
        entries = new ConstantPoolEntry.Baked[size];
    }

    public void add(ConstantPoolEntry.Baked entry) {
        if (idx == entries.length)
            throw new IllegalStateException("attempting to add more CP entries than expected");
        entries[idx++] = entry;
    }

    public ConstantPoolEntry[] build() {
        ConstantPoolEntry[] values = new ConstantPoolEntry[this.entries.length];

        int idx = 0;
        while (idx < values.length) {
            if (values[idx] == null)
                values[idx] = buildEntry(values, idx);
            idx++;
        }
        return values;
    }

    private ConstantPoolEntry buildEntry(ConstantPoolEntry[] values, int idx) {
        if (values[idx] != null)
            return values[idx];

        return values[idx] = entries[idx].load(i -> {
            if (i == 0) {
                return null;
            }
            return buildEntry(values, i - 1);
        });
    }
}
