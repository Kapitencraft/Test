package net.kapitencraft.scripted.lang.holder.bytecode.attributes;

import com.google.common.collect.Multimap;
import net.kapitencraft.scripted.lang.compiler.bytecode.BytecodeBuffer;
import net.kapitencraft.scripted.lang.compiler.bytecode.CacheBuffer;
import net.kapitencraft.scripted.lang.exe.load.BytecodeReader;
import net.kapitencraft.scripted.lang.holder.bytecode.Chunk;
import net.kapitencraft.scripted.lang.holder.bytecode.LineNumberTable;
import net.kapitencraft.scripted.lang.holder.bytecode.LocalVariableTable;

import java.util.Collection;
import java.util.List;

public class CodeAttributeInfo implements AttributeInfo, AttributeOwner {
    short maxStack;
    short maxLocals; //why is this a short?
    public Chunk chunk;
    private AttributeInfo[] attributes = new AttributeInfo[0];
    private Multimap<String, AttributeInfo> attributeLookup;

    public static CodeAttributeInfo create(Chunk chunk, LineNumberTable lineNumberTable, LocalVariableTable localVariableTable) {
        CodeAttributeInfo info = new CodeAttributeInfo();
        info.chunk = chunk;
        AttributeInfo[] infos = new AttributeInfo[2];
        infos[0] = new LineNumberTableAttributeInfo(lineNumberTable);
        infos[1] = new LocalVariableTableAttributeInfo(localVariableTable);
        info.setAttributes(infos);
        return info;
    }

    private void setAttributes(AttributeInfo[] infos) {
        this.attributes = infos;
        this.attributeLookup = AttributeOwner.createLookup(infos);
    }

    @Override
    public String name() {
        return "Code";
    }

    @Override
    public int length() {
        return 4 + chunk.code().length + chunk.handlers().length * 8;
    }

    @Override
    public void write(BytecodeBuffer bytecodeBuilder) {
        bytecodeBuilder.writeShort(maxStack);
        bytecodeBuilder.writeShort(maxLocals);
        byte[] code = chunk.code();
        bytecodeBuilder.writeInt(code.length);
        bytecodeBuilder.writeArray(code);
        Chunk.ExceptionHandler[] handlers = chunk.handlers();
        bytecodeBuilder.writeShort(handlers.length);
        for (Chunk.ExceptionHandler handler : handlers) {
            handler.toStream(bytecodeBuilder);
        }
        bytecodeBuilder.writeShort(this.attributes.length);
        for (AttributeInfo attribute : this.attributes) {
            bytecodeBuilder.cache(attribute);
        }
    }

    public static AttributeInfo read(BytecodeReader reader) {
        CodeAttributeInfo info = new CodeAttributeInfo();
        info.maxStack = (short) reader.read2b();
        info.maxLocals = (short) reader.read2b();
        byte[] code = reader.readArray(reader.read4b());
        int exceptionHandlerCount = reader.read2b();
        Chunk.ExceptionHandler[] handlers = new Chunk.ExceptionHandler[exceptionHandlerCount];
        for (int i = 0; i < exceptionHandlerCount; i++) {
            handlers[i] = Chunk.ExceptionHandler.read(reader);
        }
        info.chunk = new Chunk(code, handlers);
        int attributesCount = reader.read2b();
        AttributeInfo[] attributes = new AttributeInfo[attributesCount];
        for (int i = 0; i < attributesCount; i++) {
            attributes[i] = AttributeInfo.readInfo(reader);
        }
        info.setAttributes(attributes);

        return info;
    }

    @Override
    public <T extends AttributeInfo> Collection<T> getAttribute(String name) {
        return (Collection<T>) attributeLookup.get(name);
    }

    @Override
    public boolean hasAttribute(String name) {
        return attributeLookup.containsKey(name);
    }
}
