package net.kapitencraft.scripted.lang.compiler.bytecode.optimize;

import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.Instruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.instruction.JumpInstruction;
import net.kapitencraft.scripted.lang.compiler.bytecode.optimize.impl.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class BytecodeOptimizer {
    public static final BytecodeOptimizer INSTANCE = new BytecodeOptimizer();

    //TODO stop updating local variables directly before
    private final List<Optimization> optimizations = List.of(
            new MergeEqualInstructionOptimization(),
            //backtrack unused pure instructions before POP or POP2
            new MergeLocalInvokeOptimization(),
            new JumpMergeOptimization(),
            new RemoveUnreachableOpcodesOptimization(), //remove unreachable opcodes caused by other optimizations
            new RemoveIgnoredResultInstructionsOptimization(),
            new InvertBranchAndMergeOptimization() //merge branching jump instructions followed by jump instruction
    );

    public void optimize(List<Instruction> instructions) {
        OptimizationStorage optimizationStorage = new OptimizationStorage(instructions);
        for (Optimization optimization : optimizations) {
            optimization.optimize(optimizationStorage);
        }
    }

    public static class OptimizationStorage implements Iterable<Instruction> {
        private final List<Instruction> instructions;

        private OptimizationStorage(List<Instruction> instructions) {
            this.instructions = instructions;
        }

        public Instruction getInstruction(int index) {
            return this.instructions.get(index);
        }

        public void replaceInstruction(int index, Instruction instruction) {
            this.instructions.set(index, instruction);
        }

        public void removeInstruction(int index) {
            for (Instruction instruction : this.instructions) {
                if (instruction instanceof JumpInstruction jI) {
                    if (jI.getTarget() > index) {
                        jI.setTarget(jI.getTarget() - 1);
                    }
                }
            }
            this.instructions.remove(index);
        }

        public int size() {
            return this.instructions.size();
        }

        @Override
        public @NotNull Iterator<Instruction> iterator() {
            return instructions.iterator();
        }

        public boolean isTargeted(int i) {
            for (Instruction instruction : instructions) {
                if (instruction instanceof JumpInstruction jumpInstruction && jumpInstruction.getTarget() == i)
                    return true;
            }
            return false;
        }
    }
}
