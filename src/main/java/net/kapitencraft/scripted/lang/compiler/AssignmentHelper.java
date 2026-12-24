package net.kapitencraft.scripted.lang.compiler;

import net.kapitencraft.scripted.lang.exe.Opcode;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class AssignmentHelper {

    public record Operator(Entry defaulted, Entry[] entries) {

        public Operator(Opcode defaultLoad, Opcode defaultStore, Entry[] entries) {
            this(new Entry(defaultLoad, defaultStore), entries);
        }

        public record Entry(Opcode load, Opcode store) {
        }
    }

    public static final Operator INTEGER_OPERATOR = new Operator(Opcode.I_LOAD, Opcode.I_STORE, new Operator.Entry[]{
            new Operator.Entry(Opcode.I_LOAD0, Opcode.I_STORE0),
            new Operator.Entry(Opcode.I_LOAD1, Opcode.I_STORE1),
            new Operator.Entry(Opcode.I_LOAD2, Opcode.I_STORE2),
            new Operator.Entry(Opcode.I_LOAD3, Opcode.I_STORE3)
    });
    public static final Operator DEFAULT_OPERATOR = new Operator(Opcode.A_LOAD, Opcode.A_STORE, new Operator.Entry[]{
            new Operator.Entry(Opcode.A_LOAD0, Opcode.A_STORE0),
            new Operator.Entry(Opcode.A_LOAD1, Opcode.A_STORE1),
            new Operator.Entry(Opcode.A_LOAD2, Opcode.A_STORE2),
            new Operator.Entry(Opcode.A_LOAD3, Opcode.A_STORE3)
    });

    private static final Map<ClassReference, Operator> ASSIGN_OPERATORS = Map.of(
            VarTypeManager.INTEGER.reference(), INTEGER_OPERATOR,
            VarTypeManager.FLOAT.reference(), new Operator(Opcode.F_LOAD, Opcode.F_STORE,
                    new Operator.Entry[]{
                            new Operator.Entry(Opcode.F_LOAD0, Opcode.F_STORE0),
                            new Operator.Entry(Opcode.F_LOAD1, Opcode.F_STORE1),
                            new Operator.Entry(Opcode.F_LOAD2, Opcode.F_STORE2),
                            new Operator.Entry(Opcode.F_LOAD3, Opcode.F_STORE3)
                    }),
            VarTypeManager.DOUBLE.reference(), new Operator(Opcode.D_LOAD, Opcode.D_STORE,
                    new Operator.Entry[]{
                            new Operator.Entry(Opcode.D_LOAD0, Opcode.D_STORE0),
                            new Operator.Entry(Opcode.D_LOAD1, Opcode.D_STORE1),
                            new Operator.Entry(Opcode.D_LOAD2, Opcode.D_STORE2),
                            new Operator.Entry(Opcode.D_LOAD3, Opcode.D_STORE3)
                    })
    );

    public static @NotNull AssignmentHelper.Operator.Entry getAssignOperators(int ordinal, ClassReference retType) {
        Operator operator = getAssignOperator(retType);
        if (operator.entries.length > ordinal) {
            return operator.entries[ordinal];
        }
        return operator.defaulted;
    }

    public static @NotNull AssignmentHelper.Operator getAssignOperator(ClassReference retType) {
        Operator operator = ASSIGN_OPERATORS.get(retType);
        if (operator == null)
            return DEFAULT_OPERATOR;
        return operator;
    }
}
