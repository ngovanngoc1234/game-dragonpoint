import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeBuilder;
import java.lang.classfile.CodeModel;
import java.lang.classfile.MethodModel;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Va hero.expressions.service.CEService (trong xjGameServer.jar), chuyen 2 cong thuc sat thuong ky nang
 * sang longtinh.ext.SkillBalance (ma nguon doc duoc, chinh bang service\bot.xml):
 *   magicHarmBySkill(FIFII)I          -> SkillBalance.magicHarm(FIFII)I   (Phep tinh dung ti le)
 *   weaponPhysicsAttackBySkill(IFI)I  -> SkillBalance.physAttack(IFI)I    (giong goc, them log skill_debug_log)
 * Cac ham khac giu nguyen tung byte. Class da va dat vao longtinh-ext.jar (dung truoc xjGameServer.jar tren classpath).
 *
 * Chay (JDK 24+): java PatchCEService.java <xjGameServer.jar> <thu_muc_classes_ra>
 */
public class PatchCEService {
    public static void main(String[] a) throws Exception {
        byte[] src;
        try (ZipFile z = new ZipFile(a[0])) {
            ZipEntry e = z.getEntry("hero/expressions/service/CEService.class");
            src = z.getInputStream(e).readAllBytes();
        }
        ClassDesc owner = ClassDesc.of("longtinh.ext.SkillBalance");
        Map<String, Consumer<CodeBuilder>> bodies = new HashMap<>();
        bodies.put("magicHarmBySkill(FIFII)I", cb -> cb.fload(0).iload(1).fload(2).iload(3).iload(4)
                .invokestatic(owner, "magicHarm", MethodTypeDesc.ofDescriptor("(FIFII)I")).ireturn());
        bodies.put("weaponPhysicsAttackBySkill(IFI)I", cb -> cb.iload(0).fload(1).iload(2)
                .invokestatic(owner, "physAttack", MethodTypeDesc.ofDescriptor("(IFI)I")).ireturn());

        ClassFile cf = ClassFile.of();
        ClassModel cm = cf.parse(src);
        Map<String, Integer> hit = new HashMap<>();
        byte[] out = cf.transformClass(cm, (cb, ce) -> {
            if (ce instanceof MethodModel m && bodies.containsKey(m.methodName().stringValue() + m.methodType().stringValue())) {
                String key = m.methodName().stringValue() + m.methodType().stringValue();
                hit.merge(key, 1, Integer::sum);
                cb.withMethod(m.methodName(), m.methodType(), m.flags().flagsMask(), mb -> {
                    for (var el : m) if (!(el instanceof CodeModel)) mb.with(el);
                    mb.withCode(bodies.get(key));
                });
            } else {
                cb.with(ce);
            }
        });
        for (String k : bodies.keySet()) {
            if (hit.getOrDefault(k, 0) != 1) throw new IllegalStateException("khong tim thay " + k);
        }
        Path p = Path.of(a[1], "hero", "expressions", "service", "CEService.class");
        Files.createDirectories(p.getParent());
        Files.write(p, out);
        System.out.println("Da va CEService: " + String.join(", ", bodies.keySet()) + " -> SkillBalance (" + out.length
                + " byte, ban goc " + src.length + ", class v" + cm.majorVersion() + ") -> " + p);
    }
}
