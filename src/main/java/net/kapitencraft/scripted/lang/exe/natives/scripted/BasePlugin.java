package net.kapitencraft.scripted.lang.exe.natives.scripted;

import net.kapitencraft.scripted.lang.exe.natives.ClassRegistration;
import net.kapitencraft.scripted.lang.exe.natives.ScriptedPlugin;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@ScriptedPlugin
public class BasePlugin {

    public static void registerClasses(ClassRegistration registration) {
        registration.registerClass(Object.class, "java.lang", "Object", "toString", "equals");
        registration.registerClass(Error.class, "java.lang");
        registration.registerClass(Override.class, "java.lang");
        registration.registerClass(RuntimeException.class, "java.lang");
        registration.registerClass(IndexOutOfBoundsException.class, "java.lang");
        registration.registerClass(ArithmeticException.class, "java.lang");
        registration.registerClass(VirtualMachineError.class, "java.lang");
        registration.registerClass(StackOverflowError.class, "java.lang");
        registration.registerClass(Annotation.class, "java.lang.annotations");
        registration.registerClass(String.class, "java.lang", "String");
        registration.registerClass(Throwable.class, "java.lang");
        registration.registerClass(Exception.class, "java.lang");
        registration.registerClass(Retention.class, "java.lang.annotations");
        registration.registerClass(RetentionPolicy.class, "java.lang.annotations");
        registration.registerClass(Math.class, "java.lang");
    }
}
