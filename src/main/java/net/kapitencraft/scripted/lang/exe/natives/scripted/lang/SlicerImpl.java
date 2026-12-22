package net.kapitencraft.scripted.lang.exe.natives.scripted.lang;

import net.kapitencraft.scripted.lang.exe.natives.NativeClass;

@NativeClass(pck = "scripted.lang")
public class SlicerImpl {

    public int[] intSlice(int[] original, int lBound, int hBound, int interval) {
        int min = rawStart != null ? rawStart : interval < 0 ? original.length : 0;
        int max = rawEnd != null ? rawEnd : interval < 0 ? 0 : original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        int[] out = new int[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }
}
