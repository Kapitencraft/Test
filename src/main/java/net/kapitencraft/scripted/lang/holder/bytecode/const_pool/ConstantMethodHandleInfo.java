package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;
import net.kapitencraft.scripted.lang.exe.lambda.ScriptedMethodHandle;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;

import java.io.PrintStream;
import java.util.function.Function;

public record ConstantMethodHandleInfo(byte kind, ConstantObjRefInfo obj) implements LoadableCPEntry {

    public static void read(BytecodeReader reader, ConstantPoolReader cpReader) {
        cpReader.add(new Baked((byte) reader.read(), reader.read2b()));
    }

    @Override
    public ConstantPoolEntry.Baked bake(ConstantPoolBuilder builder) {
        return new Baked(kind, builder.addEntry(obj));
    }

    @Override
    public void list(PrintStream out) {
        out.println("ConstantMethodHandleInfo");
        out.println("\tkind=" + kind);
        out.println("\tclass=" + obj.clazz.getValue());
        out.println("\tname=" + obj.nameAndType.name());
        out.println("\ttype=" + obj.nameAndType.descriptor());
    }

    @Override
    public Object load() {
        return new ScriptedMethodHandle(obj.getMethod(), obj.asMethodSignature(), kind);
    }

    public record Baked(byte kind, int objIndex) implements ConstantPoolEntry.Baked {

        @Override
        public byte getTag() {
            return 15;
        }

        @Override
        public void write(CacheBuffer buffer) {
            buffer.writeByte(kind);
            buffer.writeShort(objIndex);
        }

        @Override
        public ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter) {
            return new ConstantMethodHandleInfo(kind, (ConstantObjRefInfo) valuesGetter.apply(objIndex));
        }
    }
}