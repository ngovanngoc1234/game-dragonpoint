import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Va hero.share.service.ShareServiceImpl (trong xjGameServer.jar): ham
 *   calPlayerPower(Lhero/player/HeroPlayer;)I -> longtinh.ext.PlayerPower.calc(HeroPlayer)
 * de LUC CHIEN moi (ma nguon doc duoc o server_ext_src) duoc dung o MOI CHO: cot player.power_value khi luu
 * nhan vat va Bang Xep Hang tab "Luc Chien". Cac ham khac giu nguyen. Class da va dat vao longtinh-ext.jar
 * (dung truoc xjGameServer.jar tren classpath, giong CEService / Trade).
 * Chay (JDK 24+, khong can thu vien ngoai): java PatchSharePower.java <xjGameServer.jar> <thu_muc_classes_ra>
 * (QuanLyServer.ps1 -Action Update tu chay buoc nay khi build longtinh-ext.jar.)
 */
public class PatchSharePower {
    public static void main(String[] a) throws Exception {
        byte[] src;
        try (ZipFile z = new ZipFile(a[0])) {
            ZipEntry e = z.getEntry("hero/share/service/ShareServiceImpl.class");
            src = z.getInputStream(e).readAllBytes();
        }
        ClassDesc owner = ClassDesc.of("longtinh.ext.PlayerPower");
        MethodTypeDesc mt = MethodTypeDesc.ofDescriptor("(Lhero/player/HeroPlayer;)I");
        ClassFile cf = ClassFile.of();
        ClassModel cm = cf.parse(src);
        int[] hit = {0};
        byte[] out = cf.transformClass(cm, (clb, ce) -> {
            if (ce instanceof MethodModel mm
                    && mm.methodName().stringValue().equals("calPlayerPower")
                    && mm.methodType().stringValue().equals("(Lhero/player/HeroPlayer;)I")) {
                hit[0]++;
                clb.withMethod(mm.methodName(), mm.methodType(), mm.flags().flagsMask(),
                        mb -> mb.withCode(cob -> cob.aload(1).invokestatic(owner, "calc", mt).ireturn()));
            } else {
                clb.with(ce);
            }
        });
        if (hit[0] != 1) throw new IllegalStateException("khong tim thay calPlayerPower(HeroPlayer) trong ShareServiceImpl");
        Path p = Path.of(a[1], "hero", "share", "service", "ShareServiceImpl.class");
        Files.createDirectories(p.getParent());
        Files.write(p, out);
        System.out.println("Da va ShareServiceImpl.calPlayerPower -> PlayerPower.calc -> " + p);
    }
}
