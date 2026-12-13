import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Va hero.share.service.ShareServiceImpl (trong xjGameServer.jar): ham
 *   calPlayerPower(Lhero/player/HeroPlayer;)I -> longtinh.ext.PlayerPower.calc(HeroPlayer)
 * de LUC CHIEN moi (ma nguon doc duoc o server_ext_src) duoc dung o MOI CHO: cot player.power_value khi luu
 * nhan vat va Bang Xep Hang tab "Luc Chien". Cac ham khac giu nguyen. Class da va dat vao longtinh-ext.jar
 * (dung truoc xjGameServer.jar tren classpath, giong CEService).
 *
 * Chay (JDK 8+, can ASM 9: org.ow2.asm:asm):
 *   javac -cp asm.jar PatchSharePower.java
 *   java -cp asm.jar;. PatchSharePower <xjGameServer.jar> <thu_muc_classes_ra>
 */
public class PatchSharePower {
    public static void main(String[] a) throws Exception {
        byte[] src;
        ZipFile z = new ZipFile(a[0]);
        try {
            ZipEntry e = z.getEntry("hero/share/service/ShareServiceImpl.class");
            InputStream in = z.getInputStream(e);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            src = bo.toByteArray();
        } finally {
            z.close();
        }
        final boolean[] done = {false};
        ClassReader cr = new ClassReader(src);
        ClassWriter cw = new ClassWriter(cr, 0);
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
            @Override
            public MethodVisitor visitMethod(int acc, String name, String desc, String sig, String[] ex) {
                MethodVisitor mv = super.visitMethod(acc, name, desc, sig, ex);
                if (!name.equals("calPlayerPower") || !desc.equals("(Lhero/player/HeroPlayer;)I")) return mv;
                done[0] = true;
                mv.visitCode();
                mv.visitVarInsn(Opcodes.ALOAD, 1);
                mv.visitMethodInsn(Opcodes.INVOKESTATIC, "longtinh/ext/PlayerPower", "calc", "(Lhero/player/HeroPlayer;)I", false);
                mv.visitInsn(Opcodes.IRETURN);
                mv.visitMaxs(1, 2);
                mv.visitEnd();
                return null;   // bo than ham goc
            }
        }, 0);
        if (!done[0]) throw new IllegalStateException("Khong tim thay calPlayerPower(HeroPlayer)");
        File out = new File(a[1], "hero/share/service/ShareServiceImpl.class");
        out.getParentFile().mkdirs();
        FileOutputStream fo = new FileOutputStream(out);
        try { fo.write(cw.toByteArray()); } finally { fo.close(); }
        System.out.println("Da ghi " + out);
    }
}
