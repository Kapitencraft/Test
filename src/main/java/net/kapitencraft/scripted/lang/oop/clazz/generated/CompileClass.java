package net.kapitencraft.scripted.lang.oop.clazz.generated;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.kapitencraft.scripted.lang.compiler.analyser.FinalsPopulatedAnalyser;
import net.kapitencraft.scripted.lang.compiler.annotation.AnnotationManager;
import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuilder;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.func.ScriptedCallable;
import net.kapitencraft.scripted.lang.holder.bytecode.annotation.Annotation;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.oop.clazz.CacheableClass;
import net.kapitencraft.scripted.lang.oop.clazz.ScriptedClass;
import net.kapitencraft.scripted.lang.oop.field.CompileField;
import net.kapitencraft.scripted.lang.oop.method.CompileCallable;
import net.kapitencraft.scripted.lang.oop.method.builder.DataMethodContainer;
import net.kapitencraft.scripted.lang.oop.method.map.AbstractMethodMap;
import net.kapitencraft.scripted.lang.oop.method.map.GeneratedMethodMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class CompileClass implements CacheableClass, ScriptedClass {
    private final GeneratedMethodMap methods;
    private final Map<String, DataMethodContainer> allMethods;

    private final Map<String, CompileField> allFields;

    private final ClassReference superclass;
    private final ClassReference[] implemented;
    private final String name;
    private final String packageRepresentation;

    private final int modifiers;

    private final Annotation[] annotations;

    public CompileClass(Map<String, DataMethodContainer> methods,
                        Map<String, CompileField> fields,
                        ClassReference superclass, String name, String packageRepresentation,
                        ClassReference[] implemented,
                        int modifiers, Annotation[] annotations) {
        this.methods = new GeneratedMethodMap(methods);
        this.allMethods = methods;
        this.allFields = fields;
        this.superclass = superclass;
        this.name = name;
        this.packageRepresentation = packageRepresentation;
        this.implemented = implemented;
        this.modifiers = modifiers;
        this.annotations = annotations;
    }

    public JsonObject save(CacheBuilder cacheBuilder) {
        JsonObject object = new JsonObject();
        object.addProperty("TYPE", "class");
        object.addProperty("name", name);
        object.addProperty("superclass", VarTypeManager.getClassName(superclass));
        {
            JsonArray parentInterfaces = new JsonArray();
            Arrays.stream(this.implemented).map(VarTypeManager::getClassName).forEach(parentInterfaces::add);
            object.add("interfaces", parentInterfaces);
        }
        object.add("methods", methods.save(cacheBuilder));
        {
            JsonObject fields = new JsonObject();
            allFields.forEach((name, field) -> fields.add(name, field.cache(cacheBuilder)));
            object.add("fields", fields);
        }

        //object.add("annotations", cacheBuilder.cacheAnnotations(this.annotations, this));

        if (this.modifiers != 0) object.addProperty("modifiers", modifiers);

        return object;
    }

    @Override
    public void optimize() {
        for (DataMethodContainer value : this.allMethods.values()) {
            for (ScriptedCallable method : value.methods()) {
                if (method instanceof CompileCallable callable)
                    callable.optimize();
            }
        }
    }

    @Override
    public void analyseFinals(FinalsPopulatedAnalyser analyser) {
        List<CompileField> instanceFields = new ArrayList<>();
        this.allFields.forEach((s, compileField) -> {
            if (!compileField.isStatic())
                instanceFields.add(compileField);
        });
        analyser.apply(instanceFields);
        DataMethodContainer constructor = this.allMethods.get("<init>");
        if (constructor != null) {
            for (ScriptedCallable method : constructor.methods()) {
                analyser.check((CompileCallable) method);
            }
        } else {
            analyser.markAll();
        }
        analyser.flushErrors();
    }

    @Override
    public void processAnnotations() {
        this.allFields.forEach((s, field) -> {
            for (Annotation annotation : field.annotations()) {
                AnnotationManager.process(annotation, field);
            }
        });
        this.allMethods.forEach((s, dataMethodContainer) -> {
            dataMethodContainer.methods()
        });
    }

    @Override
    public ClassReference reference() {
        return CacheableClass.super.reference();
    }

    @Override
    public String toString() { //jesus
        return "GeneratedClass{" + name + "}[" +
                "methods=" + allMethods + ", " +
                "fields=" + allFields + ", " +
                "superclass=" + superclass + ']';
    }

    @Override
    public Object getStaticField(String name) {
        return null;
    }

    @Override
    public Object setStaticField(String name, Object val) {
        return null;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public String absoluteName() {
        return CacheableClass.super.absoluteName();
    }

    @Override
    public String pck() {
        return this.packageRepresentation;
    }

    @Override
    public @Nullable ClassReference superclass() {
        return this.superclass;
    }

    @Override
    public ScriptedCallable getMethod(String signature) {
        return null;
    }

    @Override
    public AbstractMethodMap getMethods() {
        return methods;
    }

    @Override
    public Annotation[] annotations() {
        return this.annotations;
    }

    @Override
    public int getModifiers() {
        return 0;
    }

    @Override
    public boolean isNative() {
        return false;
    }
}