package net.kapitencraft.scripted.lang.exe.natives.scripted.lang;

import net.kapitencraft.scripted.lang.exe.natives.NativeClass;

@NativeClass(pck = "scripted.lang")
public class SlicerImpl {

    //region integer
    public static int[] intSlice(int[] original, int min, int max, int interval) {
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

    public static int[] intSliceFrom(int[] original, int min, int interval) {
        int max = original.length;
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

    public static int[] intSliceTo(int[] original, int max, int interval) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        int[] out = new int[(max) / interval];
        int index = 0;
        for (int i = 0; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static int[] intSliceSimple(int[] original, int min, int max) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        int[] out = new int[max - min];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static int[] intSliceSimpleFrom(int[] original, int min) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        int[] out = new int[(max - min)];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static int[] intSliceSimpleTo(int[] original, int max) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        int[] out = new int[max];
        int index = 0;
        for (int i = 0; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static int[] doubleSliceEvery(int[] original, int interval) {
        int[] out = new int[original.length / interval];
        int index = 0;
        for (int i = 0; i < original.length; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }
    //endregion
    //region float
    public static float[] floatSlice(float[] original, int min, int max, int interval) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        float[] out = new float[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static float[] floatSliceFrom(float[] original, int min, int interval) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        float[] out = new float[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static float[] floatSliceTo(float[] original, int max, int interval) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        float[] out = new float[(max) / interval];
        int index = 0;
        for (int i = 0; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static float[] floatSliceSimple(float[] original, int min, int max) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        float[] out = new float[max - min];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static float[] floatSliceSimpleFrom(float[] original, int min) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        float[] out = new float[(max - min)];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static float[] floatSliceSimpleTo(float[] original, int max) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        float[] out = new float[max];
        int index = 0;
        for (int i = 0; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static float[] doubleSliceEvery(float[] original, int interval) {
        float[] out = new float[original.length / interval];
        int index = 0;
        for (int i = 0; i < original.length; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }
    //endregion
    //region double
    public static double[] doubleSlice(double[] original, int min, int max, int interval) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        double[] out = new double[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static double[] doubleSliceFrom(double[] original, int min, int interval) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        double[] out = new double[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static double[] doubleSliceTo(double[] original, int max, int interval) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        double[] out = new double[(max) / interval];
        int index = 0;
        for (int i = 0; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static double[] doubleSliceSimple(double[] original, int min, int max) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        double[] out = new double[max - min];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static double[] doubleSliceSimpleFrom(double[] original, int min) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        double[] out = new double[(max - min)];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static double[] doubleSliceSimpleTo(double[] original, int max) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        double[] out = new double[max];
        int index = 0;
        for (int i = 0; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static double[] doubleSliceEvery(double[] original, int interval) {
        double[] out = new double[original.length / interval];
        int index = 0;
        for (int i = 0; i < original.length; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    //endregion
    //region char
    public static char[] charSlice(char[] original, int min, int max, int interval) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        char[] out = new char[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static char[] charSliceFrom(char[] original, int min, int interval) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        char[] out = new char[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static char[] charSliceTo(char[] original, int max, int interval) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        char[] out = new char[(max) / interval];
        int index = 0;
        for (int i = 0; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static char[] charSliceSimple(char[] original, int min, int max) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        char[] out = new char[max - min];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static char[] charSliceSimpleFrom(char[] original, int min) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        char[] out = new char[(max - min)];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static char[] charSliceSimpleTo(char[] original, int max) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        char[] out = new char[max];
        int index = 0;
        for (int i = 0; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static char[] charSliceEvery(char[] original, int interval) {
        char[] out = new char[original.length / interval];
        int index = 0;
        for (int i = 0; i < original.length; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }
    //endregion
    //region Object
    public static Object[] objectSlice(Object[] original, int min, int max, int interval) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        Object[] out = new Object[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static Object[] objectSliceFrom(Object[] original, int min, int interval) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        Object[] out = new Object[(max - min) / interval];
        int index = 0;
        for (int i = min; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static Object[] objectSliceTo(Object[] original, int max, int interval) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        Object[] out = new Object[(max) / interval];
        int index = 0;
        for (int i = 0; i < max; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static Object[] objectSliceSimple(Object[] original, int min, int max) {
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        Object[] out = new Object[max - min];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static Object[] objectSliceSimpleFrom(Object[] original, int min) {
        int max = original.length;
        if (min > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        Object[] out = new Object[(max - min)];
        int index = 0;
        for (int i = min; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static Object[] objectSliceSimpleTo(Object[] original, int max) {
        if (0 > max) {
            throw new ArithmeticException("slice min must be less than max");
        }
        Object[] out = new Object[max];
        int index = 0;
        for (int i = 0; i < max; i++) {
            out[index] = original[i];
            index++;
        }
        return out;
    }

    public static Object[] doubleSliceEvery(Object[] original, int interval) {
        Object[] out = new Object[original.length / interval];
        int index = 0;
        for (int i = 0; i < original.length; i += interval) {
            out[index] = original[i];
            index++;
        }
        return out;
    }
    //endregion
}
