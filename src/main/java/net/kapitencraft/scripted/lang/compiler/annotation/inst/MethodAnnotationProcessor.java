package net.kapitencraft.scripted.lang.compiler.annotation.inst;

import net.kapitencraft.scripted.lang.compiler.annotation.AnnotationMirror;
import net.kapitencraft.scripted.lang.compiler.annotation.ProcessingEnvironment;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.oop.method.CompileCallable;

public interface MethodAnnotationProcessor extends AnnotationProcessor {

    void process(ClassReference declaring, CompileCallable field, AnnotationMirror mirror, ProcessingEnvironment environment);
}
