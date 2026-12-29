package net.kapitencraft.scripted.lang.exe.load;

import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantPoolEntry;

import java.io.InputStream;

public class BytecodeReader extends InputStream {
    private final byte[] data;
    private int index;
    private ConstantPoolEntry[] cps;

    public BytecodeReader(byte[] data) {
        this.data = data;
    }

    public <T extends ConstantPoolEntry> T readCpEntry() {
        int idx = read2b();
        if (idx == 0) return null;
        return (T) cps[idx - 1];
    }

    public void setCps(ConstantPoolEntry[] build) {
        this.cps = build;
    }

    public <T extends ConstantPoolEntry> T getCp(int idx) {
        if (idx == 0) {
            return null;
        }
        return (T) cps[idx - 1];
    }

    public int read() {
        return data[index++] & 0xFF;
    }

    public int read2b() {
        return (read() << 8) | read();
    }

    public int read4b() {
        return (read2b() << 16) | read2b();
    }

    public byte[] readArray(int l) {
        byte[] data = new byte[l];
        System.arraycopy(this.data, index, data, 0, l);
        index += l;
        return data;
    }

    public void skip(int i) {
        this.index += i;
    }
}
