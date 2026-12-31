package net.kapitencraft.scripted.lang.exe.lambda;

import net.kapitencraft.scripted.lang.func.ScriptedCallable;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantNameAndTypeInfo;

public record ScriptedMethodHandle(ScriptedCallable exe, ConstantNameAndTypeInfo signature, int kind) {
}
