package net.kapitencraft.scripted.lang.compiler.bytecode.optimize.impl;

import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.ChangeLineInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.CodeInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.Instruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.BytecodeOptimizer;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.Optimization;

public class MergeEqualInstructionOptimization implements Optimization {

    @Override
    public void optimize(BytecodeOptimizer.OptimizationStorage instructions) {
        int i = 0;
        int currentLine = -1;
        while (i + 1 < instructions.size()) {
            Instruction instruction = instructions.getInstruction(i);
            if (!(instruction instanceof CodeInstruction)) { //make sure never to delete any code instructions
                if (instruction instanceof ChangeLineInstruction(int line)) {
                    if (currentLine != line) {
                        currentLine = line;
                        i++;
                    } else
                        instructions.removeInstruction(i);
                } else if (instruction.equals(instructions.getInstruction(i + 1))) {
                    instructions.removeInstruction(i);
                } else
                    i++;
            }
        }
    }
}
