package net.kapitencraft.scripted.lang.compiler.annotation;


import net.kapitencraft.scripted.lang.compiler.error.ErrorStorage;
import net.kapitencraft.scripted.lang.holder.token.Token;

public class ProcessingEnvironment {
    private final ErrorStorage error;

    public ProcessingEnvironment(ErrorStorage error) {
        this.error = error;
    }

    public void error(Token location, String msg) {
        error.error(location, msg);
    }
}
