import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.ClassTransform;
import java.lang.classfile.instruction.ConstantInstruction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Va hero.share.service.ShareDAO (xjGameServer.jar): Bang Xep Hang lay "limit 20/30" -> "limit 100" (top 100, vuot de xem).
 * Chay (JDK 24+): java PatchShareDAO.java <xjGameServer.jar> <thu_muc_classes_ra>
 */
public class PatchShareDAO {
    public static void main(String[] a) throws Exception {
        byte[] src;
        try (ZipFile z = new ZipFile(a[0])) {
            ZipEntry e = z.getEntry("hero/share/service/ShareDAO.class");
            src = z.getInputStream(e).readAllBytes();
        }
        ClassFile cf = ClassFile.of();
        ClassModel cm = cf.parse(src);
        int[] hit = {0};
        byte[] out = cf.transformClass(cm, ClassTransform.transformingMethodBodies((cb, el) -> {
            if (el instanceof ConstantInstruction ci && ci.constantValue() instanceof String s
                    && (s.contains("limit 20") || s.contains("limit 30"))) {
                hit[0]++;
                cb.ldc(s.replace("limit 20", "limit 100").replace("limit 30", "limit 100"));
            } else {
                cb.with(el);
            }
        }));
        if (hit[0] == 0) throw new IllegalStateException("khong tim thay 'limit 20/30' trong ShareDAO");
        Path p = Path.of(a[1], "hero", "share", "service", "ShareDAO.class");
        Files.createDirectories(p.getParent());
        Files.write(p, out);
        System.out.println("Da va ShareDAO: " + hit[0] + " cau lenh -> limit 100 -> " + p);
    }
}
