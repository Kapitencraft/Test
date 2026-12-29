package net.kapitencraft.scripted.lang.holder.bytecode.const_pool;

import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.ConstantPoolBuilder;

import java.io.PrintStream;
import java.util.function.Function;

public interface ConstantPoolEntry {

    Baked bake(ConstantPoolBuilder builder);

    void list(PrintStream out);

    interface Baked {

        byte getTag();

        void write(CacheBuffer buffer);

        ConstantPoolEntry load(Function<Integer, ConstantPoolEntry> valuesGetter);
    }
}
