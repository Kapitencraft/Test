package net.kapitencraft.scripted.lang.oop.field;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kapitencraft.scripted.lang.compiler.Compiler;
import net.kapitencraft.scripted.lang.compiler.Modifiers;
import net.kapitencraft.scripted.lang.compiler.analyser.SemanticAnalyser;
import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuilder;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.holder.ast.Expr;
import net.kapitencraft.scripted.lang.holder.bytecode.annotation.Annotation;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.holder.token.Token;

public record CompileField(Token name, Expr init, ClassReference type, int modifiers,
                           Annotation[] annotations
) implements ScriptedField {

    public JsonElement cache(CacheBuilder cacheBuilder) {
        JsonObject object = new JsonObject();
        object.addProperty("type", VarTypeManager.getClassName(type));
        object.addProperty("modifiers", this.modifiers);
        object.add("annotations", cacheBuilder.cacheAnnotations(this.annotations));
        return object;
    }

    public void analyseSemantics(SemanticAnalyser analyser) {
        if (this.init != null) {
            ClassReference initType = analyser.analyseExpr(this.init);
            if (!type.isParentOf(initType)) {
                analyser.errorF(Compiler.LOCATION_ANALYSER.find(this.init), "incompatible types: %s can not be converted to %s", initType.absoluteName(), type.absoluteName());
            }
        }
    }

    @Override
    public boolean isFinal() {
        return Modifiers.isFinal(this.modifiers);
    }

    @Override
    public boolean isStatic() {
        return Modifiers.isStatic(this.modifiers);
    }
}
