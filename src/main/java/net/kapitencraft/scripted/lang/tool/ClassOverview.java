package net.kapitencraft.scripted.lang.tool;

import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;

import java.util.List;
import java.util.Map;

public class ClassOverview {
    //type of this class and its super class
    ClassReference type, superclass;

    //types of interface classes
    ClassReference[] interfaces;

    //signatures -> access flags maps
    Map<String, Integer> methods;
    Map<String, Integer> fields;


    public static ClassOverview createForClass(byte[] data) {

    }
}
