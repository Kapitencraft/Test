package net.kapitencraft.scripted.lang.compiler.annotation;


import net.kapitencraft.scripted.lang.compiler.annotation.inst.FieldAnnotationProcessor;
import net.kapitencraft.scripted.lang.holder.bytecode.annotation.Annotation;
import net.kapitencraft.scripted.lang.oop.field.CompileField;
import net.kapitencraft.scripted.lang.oop.method.CompileCallable;

import java.util.ArrayList;
import java.util.List;

public class AnnotationManager {
    private static final List<FieldAnnotationProcessor> processors = new ArrayList<>();

    public static void process(Annotation annotation, CompileField field) {
        AnnotationMirror mirror = annotation.mirror();

        for (FieldAnnotationProcessor processor : processors) {
            if (processor.getSupportedTypes().contains(mirror.getType())) {
                //processor.process(mirror, );
            }
        }
    }

    public static void process(Annotation annotation, CompileCallable field) {
        AnnotationMirror mirror = annotation.mirror();

        for (FieldAnnotationProcessor processor : processors) {
            if (processor.getSupportedTypes().contains(mirror.getType())) {
                //processor.process(mirror, );
            }
        }
    }
}
