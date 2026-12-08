import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Va hero.npc.function.system.Trade (xjGameServer.jar): ten tab cua hang giap lay tu Armor$ArmorType.getDesc()
 * (tieng Trung, client khong hien duoc -> tab trong) -> doi sang longtinh.ext.ShopNames.armorTab (tieng Viet).
 * Chay (JDK 24+): java PatchTrade.java <xjGameServer.jar> <thu_muc_classes_ra>
 */
public class PatchTrade {
    public static void main(String[] a) throws Exception {
        byte[] src;
        try (ZipFile z = new ZipFile(a[0])) {
            ZipEntry e = z.getEntry("hero/npc/function/system/Trade.class");
            src = z.getInputStream(e).readAllBytes();
        }
        ClassDesc owner = ClassDesc.of("longtinh.ext.ShopNames");
        MethodTypeDesc mt = MethodTypeDesc.ofDescriptor("(Ljava/lang/Object;)Ljava/lang/String;");
        ClassFile cf = ClassFile.of();
        ClassModel cm = cf.parse(src);
        int[] hit = {0};
        byte[] out = cf.transformClass(cm, java.lang.classfile.ClassTransform.transformingMethodBodies((cb, el) -> {
            if (el instanceof InvokeInstruction inv
                    && inv.owner().asInternalName().equals("hero/item/Armor$ArmorType")
                    && inv.name().stringValue().equals("getDesc")) {
                hit[0]++;
                cb.invokestatic(owner, "armorTab", mt);
            } else {
                cb.with(el);
            }
        }));
        if (hit[0] == 0) throw new IllegalStateException("khong tim thay ArmorType.getDesc trong Trade");
        Path p = Path.of(a[1], "hero", "npc", "function", "system", "Trade.class");
        Files.createDirectories(p.getParent());
        Files.write(p, out);
        System.out.println("Da va Trade: " + hit[0] + " cho ArmorType.getDesc -> ShopNames.armorTab -> " + p);
    }
}
