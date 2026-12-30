package net.kapitencraft.scripted.lang.exe.natives.impl;

import net.kapitencraft.scripted.lang.compiler.Modifiers;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.exe.VirtualMachine;
import net.kapitencraft.scripted.lang.exe.natives.NativeClassInstance;
import net.kapitencraft.scripted.lang.exe.natives.NativeClassLoader;
import net.kapitencraft.scripted.lang.func.ScriptedCallable;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class NativeConstructor implements ScriptedCallable {
    private final ClassReference type;
    private final ClassReference[] args;
    private final ClassReference[] thrown;
    private final Constructor<?> constructor;

    public NativeConstructor(ClassReference type, ClassReference[] args, ClassReference[] thrown, Constructor<?> constructor, ClassReference declaring) {
        this.type = type;
        this.args = args;
        this.thrown = thrown;
        this.constructor = constructor;
    }

    @Override
    public ClassReference declaringClass() {
        return this.type;
    }

    @Override
    public ClassReference retType() {
        return VarTypeManager.VOID.reference();
    }

    @Override
    public ClassReference[] argTypes() {
        return args;
    }

    @Override
    public Object call(Object[] arguments) {
        try {
            return new NativeClassInstance((NativeClassImpl) this.type.get(), constructor.newInstance(NativeClassLoader.extractNatives(arguments, args, false)));
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            VirtualMachine.handleException(VirtualMachine.createException(VarTypeManager.FUNCTION_CALL_ERROR, e.getMessage()));
            return null;
        }
    }

    @Override
    public boolean isAbstract() {
        return false;
    }

    @Override
    public boolean isFinal() {
        return false;
    }

    @Override
    public boolean isStatic() {
        return false;
    }

    @Override
    public int modifiers() {
        return Modifiers.pack(Modifiers.NATIVE);
    }

    @Override
    public ClassReference[] thrown() {
        return thrown;
    }
}
