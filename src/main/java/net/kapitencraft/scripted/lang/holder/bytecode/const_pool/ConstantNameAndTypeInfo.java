package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;

import java.io.PrintStream;
import java.util.function.Function;

public record ConstantNameAndTypeInfo(ConstantUtf8Info name, ConstantUtf8Info descriptor) implements ConstantPoolEntry {
    public static void read(BytecodeReader reader, ConstantPoolReader cpReader) {
        cpReader.add(new Baked(reader.read2b(), reader.read2b()));
    }

    public static ConstantNameAndTypeInfo create(String name, String descriptor) {
        return new ConstantNameAndTypeInfo(
                ConstantUtf8Info.create(name),
                ConstantUtf8Info.create(descriptor)
        );
    }

    public String toSignature() {
        return name.value() + descriptor.value();
    }

    @Override
    public ConstantPoolEntry.Baked bake(ConstantPoolBuilder builder) {
        return new Baked(builder.addEntry(name), builder.addEntry(descriptor));
    }

    @Override
    public void list(PrintStream out) {
        out.println("ConstantNameAndTypeInfo");
        out.println("\tname=" + name.value());
        out.println("\tdescriptor=" + descriptor.value());
    }

    public record Baked(int name, int desc) implements ConstantPoolEntry.Baked {
        @Override
        public byte getTag() {
            return 12;
        }

        @Override
        public void write(CacheBuffer buffer) {
            buffer.writeShort(name);
            buffer.writeShort(desc);
        }

        @Override
        public ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter) {
            return new ConstantNameAndTypeInfo((ConstantUtf8Info) valuesGetter.apply(name), (ConstantUtf8Info) valuesGetter.apply(desc));
        }
    }
}
