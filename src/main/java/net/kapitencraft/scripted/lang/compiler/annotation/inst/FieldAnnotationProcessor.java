package net.kapitencraft.scripted.lang.compiler.annotation.inst;

import net.kapitencraft.scripted.lang.compiler.annotation.AnnotationMirror;
import net.kapitencraft.scripted.lang.compiler.annotation.ProcessingEnvironment;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.oop.field.CompileField;

public interface FieldAnnotationProcessor extends AnnotationProcessor {

    void process(ClassReference declaring, CompileField field, AnnotationMirror mirror, ProcessingEnvironment environment);
}