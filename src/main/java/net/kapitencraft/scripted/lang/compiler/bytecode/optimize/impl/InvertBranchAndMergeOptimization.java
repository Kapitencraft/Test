package net.kapitencraft.scripted.lang.compiler.bytecode.optimize.impl;

import net.kapitencraft.scripted.lang.compiler.CompareHelper;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.Instruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.JumpInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.BytecodeOptimizer;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.Optimization;
import net.kapitencraft.scripted.lang.exe.Opcode;

//called after removal of unnecessary opcodes, so some instructions might once again be targeting their direct neighbour
public class InvertBranchAndMergeOptimization implements Optimization {
    @Override
    public void optimize(BytecodeOptimizer.OptimizationStorage instructions) {
        for (int i = 0; i < instructions.size(); i++) {
            if (instructions.getInstruction(i) instanceof JumpInstruction jumpInstruction) {
                if (i < instructions.size() - 1 && jumpInstruction.getTarget() == i + 1) {
                    instructions.removeInstruction(i);
                }
                if (i < instructions.size() - 2 && jumpInstruction.code() != Opcode.GOTO && jumpInstruction.getTarget() == i + 2) {
                    //check if there's a jump instruction directly afterwards and the original only jumps over this one jump instruction
                    if (instructions.getInstruction(i + 1) instanceof JumpInstruction jI && !instructions.isTargeted(i + 1) && jI.code() == Opcode.GOTO) {
                        Instruction replacement = makeJump(CompareHelper.invert(jumpInstruction.code()), jI.getTarget());
                        instructions.replaceInstruction(i, replacement);
                        instructions.removeInstruction(i + 1);
                    }
                }
            }
        }
    }

    private static Instruction makeJump(Opcode code, int idx) {
        JumpInstruction i = new JumpInstruction(code);
        i.setTarget(idx);
        return i;
    }
}
