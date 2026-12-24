package net.kapitencraft.scripted.lang.compiler.bytecode;

import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;

public class SliceHelper {
    public static String getSlicerName(boolean hasMin, boolean hasMax, boolean hasInterval) {
        if (hasMin) {
            if (hasMax) {
                //hasMin, hasMax
                if (hasInterval) {
                    return "Slice";
                } else {
                    return "SliceSimple";
                }
            } else {
                //hasMin, doesn't haveMax
                if (hasInterval) {
                    return "SliceFrom";
                } else {
                    return "SliceSimpleFrom";
                }
            }
        } else {
            if (hasMax) {
                //doesn't haveMin, hasMax
                if (hasInterval) {
                    return "SliceTo";
                } else {
                    return "SliceSimpleTo";
                }
            } else {
                if (hasInterval) {
                    return "SliceEvery";
                }
                throw new IllegalArgumentException("may not have no slicer argument");
            }
        }
    }

    public static String getSlicerTypeName(ClassReference reference) {
        if (reference.is(VarTypeManager.INTEGER)) {
            return "int";
        } else if (reference.is(VarTypeManager.FLOAT)) {
            return "float";
        } else if (reference.is(VarTypeManager.DOUBLE)) {
            return "double";
        } else if (reference.is(VarTypeManager.CHAR)) {
            return "char";
        }
        return "object";
    }
}
