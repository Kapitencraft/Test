package net.kapitencraft.scripted.lang.holder.bytecode.attributes;

import net.kapitencraft.scripted.lang.compiler.bytecode.BytecodeBuffer;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantClassInfo;

import java.util.Arrays;

//TODO this is pain
public class StackMapTableAttributeInfo implements AttributeInfo {
    private final Frame[] frames;

    private StackMapTableAttributeInfo(Frame[] frames) {
        this.frames = frames;
    }


    public static AttributeInfo read(BytecodeReader reader) {
        int frameCount = reader.read2b();
        Frame[] frames = new Frame[frameCount];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = Frame.read(reader);
        }
        return new StackMapTableAttributeInfo(frames);
    }

    @Override
    public String name() {
        return "StackMapTable";
    }

    @Override
    public int length() {
        int length = 2;
        for (Frame frame : frames) {
            length += frame.length();
        }
        return length;
    }

    @Override
    public void write(BytecodeBuffer bytecodeBuilder) {
        bytecodeBuilder.writeShort(this.frames.length);
        for (Frame frame : this.frames) {
            bytecodeBuilder.writeByte(frame.tag());
            frame.writeData(bytecodeBuilder);
        }
    }

    //region verify
    interface VerificationType {
        static void doWrite(VerificationType type, BytecodeBuffer bytecodeBuffer) {
            bytecodeBuffer.writeByte(type.tag());
            type.write(bytecodeBuffer);
        }

        static VerificationType read(BytecodeReader reader) {
            int tag = reader.read();
            return switch (tag) {
                case 0 -> TopVariable.INSTANCE;
                case 1 -> IntegerVariable.INSTANCE;
                case 2 -> FloatVariable.INSTANCE;
                case 3 -> DoubleVariable.INSTANCE;
                case 4 -> LongVariable.INSTANCE;
                case 5 -> NullVariable.INSTANCE;
                case 6 -> UninitializedThis.INSTANCE;
                case 7 -> new ObjectVariable(reader.readCpEntry());
                case 8 -> new UninitializedVariable(reader.read2b());
                default -> throw new IllegalArgumentException("unknown VerificationType tag: " + tag);
            };
        }

        int tag();

        default void write(BytecodeBuffer bytecodeBuilder) {
        }

        default int length() {
            return 1;
        }
    }

    record TopVariable() implements VerificationType {
        public static final VerificationType INSTANCE = new TopVariable();

        @Override
        public int tag() {
            return 0;
        }
    }

    record IntegerVariable() implements VerificationType {
        public static final VerificationType INSTANCE = new IntegerVariable();

        @Override
        public int tag() {
            return 1;
        }
    }

    record FloatVariable() implements VerificationType {
        public static final VerificationType INSTANCE = new FloatVariable();

        @Override
        public int tag() {
            return 2;
        }
    }

    record DoubleVariable() implements VerificationType {
        public static final VerificationType INSTANCE = new DoubleVariable();

        @Override
        public int tag() {
            return 3;
        }
    }

    record LongVariable() implements VerificationType {
        public static final VerificationType INSTANCE = new LongVariable();

        @Override
        public int tag() {
            return 4;
        }
    }

    record NullVariable() implements VerificationType {
        public static final VerificationType INSTANCE = new NullVariable();

        @Override
        public int tag() {
            return 5;
        }
    }

    record UninitializedThis() implements VerificationType {
        public static final VerificationType INSTANCE = new UninitializedThis();

        @Override
        public int tag() {
            return 6;
        }
    }

    record ObjectVariable(ConstantClassInfo classInfo) implements VerificationType {


        @Override
        public int tag() {
            return 7;
        }

        @Override
        public void write(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.extractCPEntry(classInfo);
        }

        @Override
        public int length() {
            return 3;
        }

    }

    record UninitializedVariable(int offset) implements VerificationType {


        @Override
        public int tag() {
            return 8;
        }

        @Override
        public void write(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.writeShort(offset);
        }

        @Override
        public int length() {
            return 3;
        }

    }

    //endregion
    //region frames
    interface Frame {
        static Frame read(BytecodeReader reader) {
            int tag = reader.read();
            if (tag < 64) {
                return new SameFrame(tag);
            } else if (tag < 128) {
                return new SameLocals1StackItemFrame(tag, VerificationType.read(reader));
            } else if (tag < 247) {
                throw new IllegalArgumentException("no StackMapTableFrame for tag: " + tag);
            } else if (tag == 247) {
                return new SameLocals1StackItemFrameExtended(reader.read2b(), VerificationType.read(reader));
            } else if (tag < 251) {
                return new ChopFrame(tag, reader.read2b());
            } else if (tag == 251) {
                return new SameFrameExtended(reader.read2b());
            } else if (tag < 255) {
                int offset = reader.read2b();
                VerificationType[] values = new VerificationType[tag - 251];
                for (int i = 0; i < values.length; i++) {
                    values[i] = VerificationType.read(reader);
                }
                return new AppendFrame(tag, offset, values);
            } else if (tag == 255) {
                int offset = reader.read2b();
                VerificationType[] locals = new VerificationType[reader.read2b()];
                for (int i = 0; i < locals.length; i++) {
                    locals[i] = VerificationType.read(reader);
                }
                VerificationType[] stackItems = new VerificationType[reader.read2b()];
                for (int i = 0; i < stackItems.length; i++) {
                    stackItems[i] = VerificationType.read(reader);
                }
                return new FullFrame(offset, locals, stackItems);
            }
            throw new IllegalArgumentException("no StackMapTableFrame for tag: " + tag);
        }

        int tag();

        void writeData(BytecodeBuffer bytecodeBuilder);

        int length();
    }

    record SameFrame(int tag) implements Frame {

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
        }

        @Override
        public int length() {
            return 1;
        }
    }

    record SameLocals1StackItemFrame(int tag, VerificationType type) implements Frame {

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
            VerificationType.doWrite(type, bytecodeBuilder);
        }

        @Override
        public int length() {
            return 1 + type.length();
        }
    }

    record SameLocals1StackItemFrameExtended(int offset, VerificationType type) implements Frame {

        @Override
        public int tag() {
            return 247;
        }

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.writeShort(offset);
            VerificationType.doWrite(type, bytecodeBuilder);
        }

        @Override
        public int length() {
            return 3 + type.length();
        }
    }

    record ChopFrame(int tag, int offset) implements Frame {

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.writeShort(offset);
        }

        @Override
        public int length() {
            return 3;
        }
    }

    record SameFrameExtended(int offset) implements Frame {
        @Override
        public int tag() {
            return 251;
        }

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.writeShort(offset);
        }

        @Override
        public int length() {
            return 3;
        }
    }

    record AppendFrame(int tag, int offset, VerificationType[] verifications) implements Frame {

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.writeShort(offset);
            //no need to write the amount as it is given by the tag
            for (VerificationType verification : verifications) {
                VerificationType.doWrite(verification, bytecodeBuilder);
            }
        }

        @Override
        public int length() {
            return 3 + Arrays.stream(verifications).mapToInt(VerificationType::length).sum();
        }
    }

    record FullFrame(int offset, VerificationType[] locals, VerificationType[] stackItems) implements Frame {

        @Override
        public int tag() {
            return 255;
        }

        @Override
        public void writeData(BytecodeBuffer bytecodeBuilder) {
            bytecodeBuilder.writeShort(offset);
            bytecodeBuilder.writeShort(locals.length);
            for (VerificationType local : locals) {
                VerificationType.doWrite(local, bytecodeBuilder);
            }
            bytecodeBuilder.writeShort(stackItems.length);
            for (VerificationType stackItem : stackItems) {
                VerificationType.doWrite(stackItem, bytecodeBuilder);
            }
        }

        @Override
        public int length() {
            return 3 +
                    Arrays.stream(locals).mapToInt(VerificationType::length).sum() +
                    Arrays.stream(stackItems).mapToInt(VerificationType::length).sum();
        }
    }
    //endregion frames
}
