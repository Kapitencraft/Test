package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.oop.clazz.ScriptedClass;

import java.io.PrintStream;
import java.util.function.Function;

/**
 * @param target Utf8 Info
 */
public record ConstantClassInfo(ConstantUtf8Info target) implements ConstantPoolEntry {
    public static ConstantClassInfo create(String classLoc) {
        return new ConstantClassInfo(ConstantUtf8Info.create(classLoc));
    }

    public static ConstantClassInfo create(ScriptedClass reference) {
        return create(VarTypeManager.getClassFileBinaryName(reference));
    }

    public static ConstantClassInfo create(ClassReference reference) {
        return create(VarTypeManager.getClassFileBinaryName(reference));
    }

    @Override
    public ConstantPoolEntry.Baked bake(ConstantPoolBuilder builder) {
        return new Baked(builder.addEntry(target));
    }

    @Override
    public void list(PrintStream out) {
        out.println("ConstantClassInfo");
        out.println("\ttarget=" + target.value());
    }

    public static void read(BytecodeReader reader, ConstantPoolReader cpReader) {
        cpReader.add(new Baked(reader.read2b()));
    }

    public record Baked(int target) implements ConstantPoolEntry.Baked {
        @Override
        public byte getTag() {
            return 7;
        }

        @Override
        public void write(CacheBuffer buffer) {
            buffer.writeShort(target);
        }

        @Override
        public ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter) {
            return new ConstantClassInfo((ConstantUtf8Info) valuesGetter.apply(target));
        }
    }

    public ClassReference toReference() {
        return VarTypeManager.readCFBinaryClassName(this.target.value());
    }

    public ScriptedClass parse() {
        return VarTypeManager.directFlatParse(this.target.value());
    }

    public String getValue() {
        return this.target.value();
    }
}
