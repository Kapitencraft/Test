package net.kapitencraft.scripted.lang.holder.class_ref;

import net.kapitencraft.scripted.lang.holder.class_ref.generic.GenericStack;
import net.kapitencraft.scripted.lang.oop.clazz.ScriptedClass;

public class ArrayClassReference extends ClassReference {
    private final ClassReference origin;

    public ArrayClassReference(String name, String pck, ClassReference origin) {
        super(name, pck);
        this.origin = origin;
    }

    @Override
    public boolean exists() {
        return origin.exists();
    }

    @Override
    public ScriptedClass get(GenericStack generics) {
        return origin.get(generics).array();
    }

    public ClassReference getCompoundType() {
        return origin;
    }
}
