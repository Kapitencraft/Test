package net.kapitencraft.scripted.lang.exe.natives.scripted.lang;

import net.kapitencraft.scripted.lang.exe.Interpreter;
import net.kapitencraft.scripted.lang.exe.natives.NativeClass;
import net.kapitencraft.scripted.lang.exe.natives.Rename;

@NativeClass(pck = "scripted.lang")
public class System {

    @Rename("print")
    public static void println(Object in) {
        Interpreter.output.accept(Interpreter.stringify(in));
    }

    @Rename("print")
    public static void println(int in) {
        Interpreter.output.accept(Integer.toString(in));
    }

    @Rename("print")
    public static void println(float in) {
        Interpreter.output.accept(Float.toString(in));
    }

    @Rename("print")
    public static void println(double in) {
        Interpreter.output.accept(Double.toString(in));
    }

    @Rename("print")
    public static void println(boolean in) {
        Interpreter.output.accept(Boolean.toString(in));
    }

    public static int time() {
        return (int) (Interpreter.elapsedNanos() / 1_000_000); //divide by nano -> milli ratio
    }

    public static int[] range(int min, int max) {
        int[] range = new int[max - min];
        for (int i = min; i < max; i++) {
            range[i - min] = i;
        }
        return range;
    }

    public static int[] range(int min, int max, int step) {
        int[] range = new int[(max - min) / step];
        for (int i = min; i < max; i+=step) {
            range[i - min] = i;
        }
        return range;
    }

    public static String combine(String a, String b) {
        return a + b;
    }
}
