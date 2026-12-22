package net.kapitencraft.scripted.lang.compiler.bytecode.instruction;

import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.LoadableCPEntry;

public class LDCWideInstruction extends LDCInstruction {
    //TODO change to expand 1 vs 2 bytes
    public LDCWideInstruction(LoadableCPEntry value) {
        super(value);
    }
}
