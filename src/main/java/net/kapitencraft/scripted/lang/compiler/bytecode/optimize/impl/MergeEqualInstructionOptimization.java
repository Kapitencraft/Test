package net.kapitencraft.scripted.lang.compiler.bytecode.optimize.impl;

import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.ChangeLineInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.BytecodeOptimizer;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.Optimization;

public class MergeEqualInstructionOptimization implements Optimization {

    @Override
    public void optimize(BytecodeOptimizer.OptimizationStorage instructions) {
        int i = 0;
        int currentLine = -1;
        while (i + 1 < instructions.size()) {
            if (instructions.getInstruction(i) instanceof ChangeLineInstruction(int line)) {
                if (currentLine != line) {
                    currentLine = line;
                    i++;
                } else
                    instructions.removeInstruction(i);
            } else if (instructions.getInstruction(i).equals(instructions.getInstruction(i + 1))) {
                instructions.removeInstruction(i);
            } else
                i++;
        }
    }
}
