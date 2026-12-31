package net.kapitencraft.scripted.lang.compiler.bytecode.optimize.impl;

import net.kapitencraft.scripted.lang.compiler.CompareHelper;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.CodeInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.Instruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.JumpInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.BytecodeOptimizer;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.Optimization;
import net.kapitencraft.scripted.lang.exe.Opcode;

/**
 * merges {@code JUMP} instructions targeting other JUMP instructions
 */
public class JumpMergeOptimization implements Optimization {

    @Override
    public void optimize(BytecodeOptimizer.OptimizationStorage instructions) {
        int i = 0;
        while (i < instructions.size()) {
            if (instructions.getInstruction(i) instanceof JumpInstruction jumpInstruction) {
                if (jumpInstruction.getTarget() == i + 1)
                    instructions.removeInstruction(i);
                else if (instructions.getInstruction(jumpInstruction.getTarget()) instanceof JumpInstruction jI) {
                    if (jI.code() == Opcode.GOTO) {
                        jumpInstruction.setTarget(jI.getTarget());
                        i = 0;
                    } else {
                        if (i > 0) {
                            if (instructions.getInstruction(i - 1) instanceof CodeInstruction codeInstruction) {
                                if (codeInstruction.code() == Opcode.I_0) {
                                    if (CompareHelper.shouldBranchOnFalse(jI.code())) {
                                        instructions.replaceInstruction(i - 1, makeGoto(jI.getTarget()));
                                    } else {
                                        instructions.replaceInstruction(i - 1, makeGoto(jumpInstruction.getTarget() + 1));
                                    }
                                    i = 0;
                                } else if (codeInstruction.code() == Opcode.I_1) {
                                    if (CompareHelper.shouldBranchOnTrue(jumpInstruction.code())) {
                                        instructions.replaceInstruction(i - 1, makeGoto(jI.getTarget()));
                                        i = 0;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (i > 0 && CompareHelper.isSimpleIntCompare(jumpInstruction.code())) {
                        if (instructions.getInstruction(i - 1) instanceof CodeInstruction codeInstruction) {
                            if (codeInstruction.code() == Opcode.I_0) {
                                if (CompareHelper.shouldBranchOnFalse(jumpInstruction.code())) {
                                    instructions.replaceInstruction(i - 1, makeGoto(jumpInstruction.getTarget()));
                                } else {
                                    instructions.replaceInstruction(i - 1, makeGoto(i + 1));
                                }
                                i = 0;
                            } else if (codeInstruction.code() == Opcode.I_1) {
                                if (CompareHelper.shouldBranchOnTrue(jumpInstruction.code())) {
                                    instructions.replaceInstruction(i - 1, makeGoto(jumpInstruction.getTarget()));
                                } else {
                                    instructions.replaceInstruction(i - 1, makeGoto(i + 1));
                                }
                                i = 0;
                            }
                        }
                    }
                }
            }
            i++;
        }
    }

    private static Instruction makeJump(Opcode code, int idx) {
        JumpInstruction i = new JumpInstruction(code);
        i.setTarget(idx);
        return i;
    }

    private static Instruction makeGoto(int idx) {
        return makeJump(Opcode.GOTO, idx);
    }
}
