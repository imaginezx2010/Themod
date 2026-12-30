import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Checks a mod JAR for the fault that crashed 1.0.0.
 * Usage: java tools/VerifyJar.java path/to/mod.jar
 */
public class VerifyJar {
    private static final int JAVA_25 = 69;

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: java VerifyJar.java <mod.jar>");
            System.exit(2);
        }
        List<String> problems = new ArrayList<>();
        int classes = 0;
        try (ZipFile jar = new ZipFile(args[0])) {
            for (ZipEntry entry : java.util.Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) {
                    continue;
                }
                classes++;
                String fault = inspect(jar.getInputStream(entry).readAllBytes());
                if (fault != null) {
                    problems.add(entry.getName() + ": " + fault);
                }
            }
            checkMetadata(jar, problems);
        }
        if (classes == 0) {
            problems.add("The JAR contains no classes");
        }
        if (!problems.isEmpty()) {
            problems.forEach(p -> System.err.println("BAD  " + p));
            System.exit(1);
        }
        System.out.println("OK   " + classes + " classes and all entrypoints are valid");
    }

    /** Walks the constant pool the same way ASM's ClassReader does. */
    private static String inspect(byte[] data) {
        if (data.length < 10) {
            return "file is too short";
        }
        ByteBuffer in = ByteBuffer.wrap(data);
        if (in.getInt() != 0xCAFEBABE) {
            return "not a Java class file";
        }
        in.getShort();
        int major = Short.toUnsignedInt(in.getShort());
        if (major < 45 || major > JAVA_25) {
            return "class version " + major + " is not supported by Java 25";
        }
        int count = Short.toUnsignedInt(in.getShort());
        try {
            for (int i = 1; i < count; i++) {
                int at = in.position();
                int tag = in.get();
                int size = switch (tag) {
                    case 1 -> Short.toUnsignedInt(in.getShort());
                    case 3, 4, 9, 10, 11, 12, 17, 18 -> 4;
                    case 5, 6 -> 8;
                    case 7, 8, 16, 19, 20 -> 2;
                    case 15 -> 3;
                    default -> -1;
                };
                if (size < 0) {
                    return "invalid constant-pool tag " + (tag & 0xFF) + " at byte " + at
                            + " (this is the ClassReader crash)";
                }
                in.position(in.position() + size);
                if (tag == 5 || tag == 6) {
                    i++;
                }
            }
        } catch (RuntimeException e) {
            return "constant pool runs past the end of the file";
        }
        return in.remaining() < 8 ? "file is cut off after the constant pool" : null;
    }

    private static void checkMetadata(ZipFile jar, List<String> problems) throws IOException {
        ZipEntry entry = jar.getEntry("fabric.mod.json");
        if (entry == null) {
            problems.add("fabric.mod.json is missing");
            return;
        }
        String json = new String(jar.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
        if (json.contains("${")) {
            problems.add("fabric.mod.json: the version was not filled in");
        }
        Matcher name = Pattern.compile("\"(dev\\.thamod\\.[\\w.$]+)\"").matcher(json);
        boolean found = false;
        while (name.find()) {
            found = true;
            if (jar.getEntry(name.group(1).replace('.', '/') + ".class") == null) {
                problems.add("entrypoint class is missing: " + name.group(1));
            }
        }
        if (!found) {
            problems.add("fabric.mod.json has no dev.thamod entrypoint");
        }
        Matcher icon = Pattern.compile("\"icon\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        if (icon.find() && jar.getEntry(icon.group(1)) == null) {
            problems.add("icon is missing: " + icon.group(1));
        }
    }
}
