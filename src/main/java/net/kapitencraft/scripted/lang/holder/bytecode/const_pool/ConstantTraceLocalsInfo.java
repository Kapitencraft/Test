package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.function.Function;

public record ConstantTraceLocalsInfo(byte[] data) implements ConstantPoolEntry {

    public static void read(BytecodeReader reader, ConstantPoolReader reader1) {
        int length = reader.read2b();
        reader1.add(new Baked(reader.readArray(length)));
    }

    @Override
    public ConstantPoolEntry.Baked bake(ConstantPoolBuilder builder) {
        return new Baked(data);
    }

    @Override
    public void list(PrintStream out) {
        out.println("ConstantTraceLocalsInfo");
        out.println("\tdata=" + Arrays.toString(data));
    }

    public record Baked(byte[] data) implements ConstantPoolEntry.Baked {
        @Override
        public byte getTag() {
            return 2;
        }

        @Override
        public void write(CacheBuffer buffer) {
            buffer.writeShort(data.length);
            buffer.writeArray(data);
        }

        @Override
        public ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter) {
            return new ConstantTraceLocalsInfo(data);
        }
    }
}
