package base;

/**
 * Diem moc de nen tang khac (ban Android) nhan duong dan tai nguyen cua moi anh vua nap,
 * vd de gan ban anh HD. Ban J2ME khong dat hook nen khong anh huong.
 */
public interface HdHook {
  void onRegister(Object image, String path);
}
