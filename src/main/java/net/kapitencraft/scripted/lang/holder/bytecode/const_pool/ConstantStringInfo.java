package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;

import java.io.PrintStream;
import java.util.function.Function;

public record ConstantStringInfo(ConstantUtf8Info string) implements LoadableCPEntry {
    public static ConstantStringInfo create(String value) {
        return new ConstantStringInfo(ConstantUtf8Info.create(value));
    }

    @Override
    public ConstantPoolEntry.Baked bake(ConstantPoolBuilder builder) {
        return new Baked(builder.addEntry(string));
    }

    @Override
    public void list(PrintStream out) {
        out.println("ConstantStringInfo");
        out.println("\tstring=" + string.value());
    }

    public static void read(BytecodeReader reader, ConstantPoolReader cpReader) {
        cpReader.add(new Baked(reader.read2b()));
    }

    @Override
    public Object load() {
        return string.value();
    }

    public record Baked(int string) implements ConstantPoolEntry.Baked {
        @Override
        public byte getTag() {
            return 8;
        }

        @Override
        public void write(CacheBuffer buffer) {
            buffer.writeShort(string);
        }

        @Override
        public ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter) {
            return new ConstantStringInfo((ConstantUtf8Info) valuesGetter.apply(string));
        }
    }
}
