package net.kapitencraft.scripted.lang.compiler.bytecode.optimize.impl;

import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.CodeInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.JumpInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.BytecodeOptimizer;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.SimpleOptimization;
import net.kapitencraft.scripted.lang.exe.Opcode;

/**
 * replaces {@code JUMP_IF_FALSE} instructions with pure {@code JUMP} instruction if the original is prefixed by a {@code FALSE} instruction
 */
public class JumpIfFalseAfterFalseOptimization implements SimpleOptimization {
    @Override
    public void tryExecute(BytecodeOptimizer.OptimizationStorage optimizationStorage, int index) {
        if (optimizationStorage.getInstruction(index) instanceof CodeInstruction cI && optimizationStorage.getInstruction(index + 1) instanceof JumpInstruction jI
        ) {
            if ((cI.code() == Opcode.I_0 && //false
                    (jI.code() == Opcode.IF_EQ) || jI.code() == Opcode.IF_GE || jI.code() == Opcode.IF_LE) ||
                    (cI.code() == Opcode.I_1 && jI.code() == Opcode.IF_GT)
            ) {
                JumpInstruction instruction = new JumpInstruction(Opcode.GOTO);
                instruction.setTarget(jI.getTarget());
                optimizationStorage.replaceInstruction(index, instruction);
            }
        }
    }
}
