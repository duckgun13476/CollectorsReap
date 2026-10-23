import java.nio.file.*;
import java.util.*;
import java.util.jar.JarFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Retarget the single deprecated FD tag alias; preserve every other instruction/member. */
public final class PatchPortobello {
    private static byte[] write(ClassNode node) {
        ClassWriter writer = new ClassWriter(0); node.accept(writer); return writer.toByteArray();
    }
    public static void main(String[] args) throws Exception {
        ClassNode node = new ClassNode();
        try (JarFile jar = new JarFile(args[0])) {
            new ClassReader(jar.getInputStream(jar.getJarEntry(
                "net/brdle/collectorsreap/common/block/PortobelloBlock.class")).readAllBytes()).accept(node,0);
        }
        byte[] before = write(node);
        List<FieldInsnNode> changed = new ArrayList<>();
        String owner = "vectorwing/farmersdelight/common/tag/ModTags";
        for (MethodNode method : node.methods) for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof FieldInsnNode field && field.owner.equals(owner)
                && field.name.equals("MUSHROOM_COLONY_GROWABLE_ON")) {
                if (!method.name.equals("randomTick") || field.getOpcode()!=Opcodes.GETSTATIC)
                    throw new IllegalStateException("Unexpected target site");
                field.owner=owner+"$Blocks"; changed.add(field);
            }
        }
        if (changed.size()!=1) throw new IllegalStateException("Expected exactly one old tag access");
        byte[] patched = write(node);
        changed.forEach(field -> field.owner=owner);
        if (!Arrays.equals(before,write(node))) throw new IllegalStateException("Unrelated mutation");
        Path out=Path.of(args[1]).toAbsolutePath(); Files.createDirectories(out.getParent()); Files.write(out,patched);
        System.out.println("PASS: one randomTick tag owner retargeted; reverse serialization identical");
    }
}
