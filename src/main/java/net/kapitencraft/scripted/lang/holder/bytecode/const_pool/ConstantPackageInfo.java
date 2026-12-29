package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;

import java.io.PrintStream;
import java.util.function.Function;

public class ConstantPackageInfo implements ConstantPoolEntry {
    @Override
    public ConstantPoolEntry.Baked bake(ConstantPoolBuilder builder) {
        return new Baked();
    }

    @Override
    public void list(PrintStream out) {
        out.println("ConstantPackageInfo");
    }

    public record Baked() implements ConstantPoolEntry.Baked {
        @Override
        public byte getTag() {
            return 20;
        }

        @Override
        public void write(CacheBuffer buffer) {

        }

        @Override
        public ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter) {
            return new ConstantPackageInfo();
        }
    }
}