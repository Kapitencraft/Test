package net.kapitencraft.scripted.lang.exe.natives;

import net.kapitencraft.scripted.lang.oop.clazz.ScriptedClass;
import net.kapitencraft.scripted.lang.oop.clazz.inst.ClassInstance;
import net.kapitencraft.scripted.lang.exe.natives.impl.NativeClassImpl;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class NativeClassInstance implements ClassInstance {
    private final Object obj;
    private final NativeClassImpl type;

    public NativeClassInstance(NativeClassImpl type, Object obj) {
        this.obj = obj;
        this.type = type;
    }

    public Object getObject() {
        return obj;
    }

    @Override
    public String toString() {
        return obj.toString();
    }

    @Override
    public void assignField(String name, Object val) {
        type.fields().get(name).set(obj, NativeClassLoader.extractNative(val, type.reference()));
    }

    @Override
    public Object getField(String name) {
        return type.fields().get(name).get(obj);
    }

    @Override
    public ScriptedClass getType() {
        return type;
    }
}
