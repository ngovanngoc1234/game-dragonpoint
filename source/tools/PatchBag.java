import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.ClassTransform;
import java.lang.classfile.CodeElement;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.ConstantInstruction;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

/**
 * Tui do 64 o, mo rong bang vat pham "Tui Mo Rong" thay vi tru diem.
 *  - SingleGoodsBag/EquipmentBag.upgrade: tran 40 -> 64, moi lan +1 o (thay vi +8).
 *  - GoodsServiceImpl.searchUpgradeBag/upgradeBag: so lan mo rong toi da 3 -> 6; cau hoi/bao loi noi ve vat pham;
 *    reducePoint(...) -> longtinh.ext.BagExpanUse.consume(...) (tru 1 Tui Mo Rong).
 * Chay (JDK 24+): java PatchBag.java <xjGameServer.jar> <thu_muc_classes_ra>
 */
public class PatchBag {
    static int hits;

    public static void main(String[] a) throws Exception {
        try (ZipFile z = new ZipFile(a[0])) {
            for (String c : new String[] {"hero/item/bag/SingleGoodsBag", "hero/item/bag/EquipmentBag"}) {
                byte[] src = z.getInputStream(z.getEntry(c + ".class")).readAllBytes();
                hits = 0;
                byte[] out = patch(src, (m, cb, el) -> {
                    if (m.equals("upgrade") && el instanceof ConstantInstruction ci && ci.opcode() == Opcode.BIPUSH
                            && ((Number) ci.constantValue()).intValue() == 40) {
                        hits++;
                        cb.bipush(64);
                        return true;
                    }
                    if (m.equals("upgrade") && el instanceof ConstantInstruction ci && ci.opcode() == Opcode.BIPUSH
                            && ((Number) ci.constantValue()).intValue() == 8) {
                        hits++;
                        cb.iconst_1();   // moi lan mo rong 1 o (Rubi: 1 phieu = 1 o)
                        return true;
                    }
                    return false;
                });
                need(c, c.endsWith("SingleGoodsBag") ? 4 : 3);
                write(a[1], c, out);
            }
            // Nut Sap xep: cau "Chuc nang nay tam chua mo" -> longtinh.ext.BagSort.xxx(player) (tra ve cau thong bao)
            String[][] sorts = {{"OperateEquipmentBag", "equipment"}, {"OperateMedicamentBag", "medicament"},
                    {"OperateMaterialBag", "material"}, {"OperateSpecialGoodsBag", "special"}};
            for (String[] so : sorts) {
                String hc = "hero/item/clienthandler/" + so[0];
                byte[] hs = z.getInputStream(z.getEntry(hc + ".class")).readAllBytes();
                hits = 0;
                byte[] ho = patch(hs, (m, cb, el) -> {
                    if (el instanceof ConstantInstruction ci && ci.constantValue() instanceof String s
                            && s.length() < 40 && s.contains("ch\u01b0a m\u1edf")) {   // "Chuc nang nay tam chua mo"
                        hits++;
                        cb.aload(1);
                        cb.invokestatic(ClassDesc.of("longtinh.ext.BagSort"), so[1],
                                MethodTypeDesc.ofDescriptor("(Lhero/player/HeroPlayer;)Ljava/lang/String;"));
                        return true;
                    }
                    return false;
                });
                need(hc, 1);
                write(a[1], hc, ho);
            }
            String c = "hero/item/service/GoodsServiceImpl";
            byte[] src = z.getInputStream(z.getEntry(c + ".class")).readAllBytes();
            hits = 0;
            byte[] out = patch(src, (m, cb, el) -> {
                if (!m.equals("upgradeBag") && !m.equals("searchUpgradeBag")) return false;
                if (el instanceof ConstantInstruction ci && ci.opcode() == Opcode.ICONST_3) {
                    hits++;
                    cb.bipush(6);   // 16 + 6*8 = 64
                    return true;
                }
                if (el instanceof ConstantInstruction ci && ci.constantValue() instanceof String s) {
                    String r = null;
                    if (s.contains("%fn") && s.contains("%fy")) r = "Dùng 1 Túi Mở Rộng (mua trong Cửa hàng) để mở thêm 1 ô cho %fn?";
                    else if (s.contains("KNB")) r = "Bạn cần 1 Túi Mở Rộng, mua trong Cửa hàng";
                    else if (s.startsWith(", vui l")) r = "";
                    if (r != null) { hits++; cb.ldc(r); return true; }
                }
                if (m.equals("upgradeBag") && el instanceof InvokeInstruction ii) {
                    String n = ii.name().stringValue();
                    if (n.equals("reducePoint")) {
                        hits++;
                        cb.invokestatic(ClassDesc.of("longtinh.ext.BagExpanUse"), "consume", MethodTypeDesc.ofDescriptor(
                                "(Lhero/charge/service/ChargeServiceImpl;Lhero/player/HeroPlayer;IILjava/lang/String;ILhero/log/service/ServiceType;)Z"));
                        return true;
                    }
                    if (n.equals("append") && ii.typeSymbol().descriptorString().equals("(I)Ljava/lang/StringBuilder;")) {
                        hits++;
                        cb.pop();   // bo so KNB trong cau bao loi
                        return true;
                    }
                }
                return false;
            });
            System.out.println("GoodsServiceImpl: " + hits + " cho va");
            if (hits != 7) throw new IllegalStateException("GoodsServiceImpl chi va duoc " + hits + " cho");
            write(a[1], c, out);
        }
    }

    interface Rule { boolean apply(String method, java.lang.classfile.CodeBuilder cb, CodeElement el); }

    static byte[] patch(byte[] src, Rule r) {
        ClassFile cf = ClassFile.of();
        ClassModel cm = cf.parse(src);
        return cf.transformClass(cm, (clb, ce) -> {
            if (ce instanceof MethodModel mm) {
                String name = mm.methodName().stringValue();
                clb.transformMethod(mm, java.lang.classfile.MethodTransform.transformingCode((cb, el) -> {
                    if (!r.apply(name, cb, el)) cb.with(el);
                }));
            } else {
                clb.with(ce);
            }
        });
    }

    static void need(String c, int n) {
        if (hits != n) throw new IllegalStateException(c + ": va " + hits + " cho, can " + n);
        System.out.println(c + ": da va");
    }

    static void write(String dir, String c, byte[] out) throws Exception {
        Path p = Path.of(dir, (c + ".class").split("/"));
        Files.createDirectories(p.getParent());
        Files.write(p, out);
    }
}
