package net.kapitencraft.scripted.lang.exe.load;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kapitencraft.scripted.lang.PackageHolder;
import net.kapitencraft.scripted.lang.exe.Disassembler;
import net.kapitencraft.scripted.lang.exe.Interpreter;
import net.kapitencraft.scripted.lang.exe.VarTypeManager;
import net.kapitencraft.scripted.lang.exe.VirtualMachine;
import net.kapitencraft.scripted.lang.exe.test.VMTestLoader;
import net.kapitencraft.scripted.lang.func.ScriptedCallable;
import net.kapitencraft.scripted.lang.holder.bytecode.const_pool.ConstantPoolEntry;
import net.kapitencraft.scripted.lang.holder.class_ref.ClassReference;
import net.kapitencraft.scripted.lang.oop.Package;
import net.kapitencraft.scripted.lang.oop.clazz.ScriptedClass;
import net.kapitencraft.scripted.lang.oop.clazz.generated.RuntimeClass;
import net.kapitencraft.scripted.lang.oop.method.RuntimeCallable;
import net.kapitencraft.scripted.lang.oop.method.builder.DataMethodContainer;
import net.kapitencraft.tool.GsonHelper;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

public class ClassLoader {

    public static final File cacheLoc = new File("./run/cache");

    public static void main(String[] args) throws IOException {
        loadClasses();
        System.out.println("Loading complete.");
        Scanner scanner = new Scanner(System.in);
        scanner.useDelimiter("\n");
        String line = "";
        boolean profiling = false;
        while (!"exit".equals(line)) {
            if (line != null) {
                if (line.startsWith("run ")) {
                    String data = line.substring(4);
                    String classRef;
                    if (data.contains(" ")) classRef = data.substring(0, data.indexOf(' '));
                    else classRef = data;
                    ClassReference target = VarTypeManager.getClassForName(classRef);
                    if (target == null) System.err.println("unable to find class for id '" + classRef + "'");
                    else {
                        if (data.contains(" ")) data = data.substring(data.indexOf(' ') + 1);
                        else data = "";
                        VirtualMachine.runMainMethod(target.get(), data, profiling, true);
                    }
                } else if (line.startsWith("profiler")) {
                    if (line.length() < 9) {
                        System.err.println("missing parameter for profiler command. allowed values:");
                        System.err.println("\tstart\n\tend\n\ttoggle");
                    }
                    switch (line.substring(9)) {
                        case "start" -> {
                            profiling = true;
                            System.out.println("started profiler");
                        }
                        case "end" -> {
                            profiling = false;
                            System.out.println("stopped profiler");
                        }
                        case "toggle" -> {
                            profiling = !profiling;
                            System.out.println("toggled profiler. now: " + profiling);
                        }
                        default -> System.err.println("unknown profiler operation : \"" + line.substring(10) + "\"");
                    }
                } else if (line.startsWith("debug")) {
                    VirtualMachine.DEBUG = switch (line.substring(6)) {
                        case "operations" -> VirtualMachine.DebugType.OPERATIONS;
                        case "stack" -> VirtualMachine.DebugType.STACK;
                        default -> VirtualMachine.DebugType.NONE;
                    };
                    System.out.println("set debug mode to " + VirtualMachine.DEBUG);
                } else if (line.startsWith("test")) {
                    VMTestLoader.run();
                } else if (line.startsWith("speedTest")) {
                    String data = line.substring(10);
                    String classRef;
                    if (data.contains(" ")) classRef = data.substring(0, data.indexOf(' '));
                    else classRef = data;
                    ClassReference target = VarTypeManager.getClassForName(classRef);
                    if (target == null) System.err.println("unable to find class for id '" + classRef + "'");
                    else {
                        if (data.contains(" ")) data = data.substring(data.indexOf(' ') + 1);
                        else data = "";
                        long[] times = new long[10000];
                        Consumer<String> out = Interpreter.output;
                        Interpreter.output = s -> {}; //suspend output
                        for (int i = 0; i < 10000; i++) {
                            printProgress(i);
                            VirtualMachine.runMainMethod(target.get(), data, profiling, false);
                            times[i] = Interpreter.elapsedNanos();
                        }
                        Interpreter.output = out; //reactivate output
                        printProgress(10000);
                        long sum = 0;
                        for (long time : times) {
                            sum += time;
                        }
                        System.out.printf("\nspeedTested program %s: %sns average\n", classRef, sum / 10_000);
                    }
                } else if (line.startsWith("help")) {
                    System.out.println("== HELP ==");
                    System.out.println("\texit                        - Ends the Program");
                    System.out.println("\tprofiler [start|end|toggle] - Runs the appropriate profiler action");
                    System.out.println("\trun <ClassPath>             - Executes the 'main(String[])' method of that class");
                    System.out.println("\tdebug                       - toggles debug log for the VM");
                    System.out.println("\ttest                        - Runs the benchmark test");
                    System.out.println("\tspeedTest <ClassPath>       - Runs 10000 iterations of the class and calculates the average time spend");
                    System.out.println("\tlist                        - Lists all methods of the given class and their content");
                } else if (line.startsWith("list ")) {
                    String classRef = line.substring(5);
                    list(classRef);
                } else if (!line.isEmpty()) System.err.println("unknown command: \"" + line + "\"");
            }
            line = scanner.next();
        }
    }

    static void printProgress(int done) {
        int width = 40; // bar width
        int progress = (int) ((done / (double) 10000) * width);

        String bar = "[" +
                "=".repeat(progress) +
                " ".repeat(width - progress) +
                "]";

        int percent = (int) ((done / 10000.) * 100);

        System.out.print("\r" + bar + " " + percent + "%");
    }

    private static void list(String classRef) {
        if ("$all".equals(classRef)) {
            VarTypeManager.listFlat();
        } else {
            ClassReference target = VarTypeManager.getClassForName(classRef);
            if (target == null) System.err.println("unable to find class for id '" + classRef + "'");
            else {
                ScriptedClass scriptedClass = target.get();
                System.out.println("==== Info ====");
                System.out.println("Name:    " + scriptedClass.name());
                System.out.println("Package: " + scriptedClass.pck());

                if (scriptedClass instanceof RuntimeClass rC) {
                    System.out.println("\n=== Constant Pool ===");

                    ConstantPoolEntry[] entries = rC.constantPoolEntries;
                    for (int i = 0; i < entries.length; i++) {
                        ConstantPoolEntry entry = entries[i];
                        System.out.printf("%-2s: ", i);
                        entry.list(System.out);
                    }
                }
                System.out.println("\n=== Methods ===");
                Map<String, DataMethodContainer> methods = scriptedClass.methods().asMap();
                methods.forEach((string, dataMethodContainer) -> {
                    for (ScriptedCallable method : dataMethodContainer.methods()) {
                        String name = string + "(" + VarTypeManager.getArgsSignature(method.argTypes()) + ")" + VarTypeManager.getClassName(method.retType().get());
                        if (method.isNative()) {
                            System.out.println("== " + name + " ==");
                            System.out.println("<Native>");
                        } else {
                            Disassembler.disassemble((RuntimeCallable) method, (RuntimeClass) scriptedClass, name);
                        }
                        System.out.println();
                    }
                });
                System.out.println("==== Info End ====");
            }
        }
    }

    public static void loadClasses() {
        PackageHolder<VMLoaderHolder> pckSkeleton = PackageHolder.load(cacheLoc, VMLoaderHolder::new, ".scrc", ".class");
        pckSkeleton.useClasses((classes, pck) -> classes.forEach((name, vmLoaderHolder) -> loadHolderReference(pck, vmLoaderHolder)), VarTypeManager.rootPackage());
        generateClasses(pckSkeleton);
    }

    private static void loadHolderReference(Package pck, VMLoaderHolder holder) {
        pck.addClass(holder.name, holder.reference);
    }

    public static void generateClasses(PackageHolder<VMLoaderHolder> root) {
        root.useClasses((classes, pck) -> classes.forEach((name, holder1) -> pck.addNullableClass(name, holder1.loadClass())), VarTypeManager.rootPackage());
    }

    public static ClassReference loadClassReference(JsonObject object, String elementName) {
        return VarTypeManager.directParseType(GsonHelper.getAsString(object, elementName));
    }

    public static String[] loadInterfaces(JsonObject data) {
        return GsonHelper.getAsJsonArray(data, "interfaces").asList().stream().map(JsonElement::getAsString).toArray(String[]::new);
    }

    public static String pck(File file) {
        String path = file.getPath().replace(cacheLoc.getPath(), "").replace(".scrc", "");
        List<String> pckData = new ArrayList<>(List.of(path.split("/")));
        pckData = pckData.subList(1, pckData.size() - 1);
        return String.join(".", pckData);
    }
}
