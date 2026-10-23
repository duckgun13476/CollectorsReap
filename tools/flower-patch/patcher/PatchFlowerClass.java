import java.nio.file.*;
import java.util.jar.JarFile;
import java.util.Arrays;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Retain every original member; append only the compiled narrow override. */
public class PatchFlowerClass {
    public static void main(String[] args) throws Exception {
        String entry = "net/brdle/collectorsreap/common/block/TallFlowerCropBlock.class";
        ClassNode original = new ClassNode(), carrier = new ClassNode();
        try (JarFile jar = new JarFile(args[0])) {
            new ClassReader(jar.getInputStream(jar.getJarEntry(entry)).readAllBytes()).accept(original, 0);
        }
        new ClassReader(Files.readAllBytes(Path.of(args[1]))).accept(carrier, 0);
        if (!original.name.equals(carrier.name) || !original.superName.equals(carrier.superName))
            throw new IllegalStateException("Carrier identity mismatch");
        if (original.methods.stream().anyMatch(m -> m.name.equals("updateShape")))
            throw new IllegalStateException("Baseline already overrides updateShape");
        var overrides = carrier.methods.stream().filter(m -> m.name.equals("updateShape")).toList();
        if (overrides.size() != 1) throw new IllegalStateException("Expected one override");
        ClassWriter before = new ClassWriter(0);
        original.accept(before);
        original.methods.add(overrides.getFirst());
        ClassWriter writer = new ClassWriter(0);
        original.accept(writer);
        ClassNode verified = new ClassNode();
        new ClassReader(writer.toByteArray()).accept(verified, 0);
        if (!verified.methods.removeIf(m -> m.name.equals("updateShape")))
            throw new IllegalStateException("Missing override after roundtrip");
        ClassWriter withoutOverride = new ClassWriter(0);
        verified.accept(withoutOverride);
        if (!Arrays.equals(before.toByteArray(), withoutOverride.toByteArray()))
            throw new IllegalStateException("An unrelated member or class attribute changed");
        Path output = Path.of(args[2]);
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, writer.toByteArray());
        System.out.println("Appended only TallFlowerCropBlock#updateShape; original members retained");
    }
}
