package base;

import javax.microedition.lcdui.Image;

/**
 * Tao Image co kenh trong suot tu mang ARGB bang cach ma hoa thanh PNG (RGBA, khong nen) roi nap nhu anh thuong.
 * Dung thay Image.createRGBImage(..., true) vi mot so emulator xu ly alpha cua createRGBImage/drawRGB sai
 * (diem trong suot thanh mau den). Bo giai ma PNG cua emulator thi luon dung.
 */
public final class PngImage {

  private static int[] crcTable;

  private PngImage() {}

  public static Image create(int[] argb, int w, int h) {
    try {
      byte[] png = encode(argb, w, h);
      return Image.createImage(png, 0, png.length);
    } catch (Throwable t) {
      return Image.createRGBImage(argb, w, h, true);
    }
  }

  public static byte[] encode(int[] argb, int w, int h) {
    // du lieu tho: moi hang 1 byte filter (0) + w*4 byte RGBA
    int rowLen = w * 4 + 1;
    int rawLen = rowLen * h;
    byte[] raw = new byte[rawLen];
    int p = 0;
    for (int y = 0; y < h; y++) {
      raw[p++] = 0;
      for (int x = 0; x < w; x++) {
        int c = argb[y * w + x];
        raw[p++] = (byte) (c >> 16);
        raw[p++] = (byte) (c >> 8);
        raw[p++] = (byte) c;
        raw[p++] = (byte) (c >>> 24);
      }
    }
    // zlib: header + cac khoi "stored" (toi da 65535 byte) + adler32
    int blocks = (rawLen + 65534) / 65535;
    if (blocks == 0) blocks = 1;
    byte[] z = new byte[2 + rawLen + blocks * 5 + 4];
    int q = 0;
    z[q++] = 0x78;
    z[q++] = 0x01;
    int off = 0;
    for (int b = 0; b < blocks; b++) {
      int len = Math.min(65535, rawLen - off);
      z[q++] = (byte) (b == blocks - 1 ? 1 : 0);
      z[q++] = (byte) len;
      z[q++] = (byte) (len >> 8);
      z[q++] = (byte) ~len;
      z[q++] = (byte) (~len >> 8);
      System.arraycopy(raw, off, z, q, len);
      q += len;
      off += len;
    }
    int s1 = 1, s2 = 0;
    for (int i = 0; i < rawLen; i++) {
      s1 = (s1 + (raw[i] & 0xFF)) % 65521;
      s2 = (s2 + s1) % 65521;
    }
    int adler = (s2 << 16) | s1;
    z[q++] = (byte) (adler >>> 24);
    z[q++] = (byte) (adler >>> 16);
    z[q++] = (byte) (adler >>> 8);
    z[q++] = (byte) adler;
    // file PNG
    byte[] out = new byte[8 + (12 + 13) + (12 + q) + 12];
    int o = 0;
    byte[] sig = { (byte) 137, 80, 78, 71, 13, 10, 26, 10 };
    System.arraycopy(sig, 0, out, 0, 8);
    o = 8;
    byte[] ihdr = new byte[13];
    put32(ihdr, 0, w);
    put32(ihdr, 4, h);
    ihdr[8] = 8;    // 8 bit
    ihdr[9] = 6;    // RGBA
    ihdr[10] = 0;
    ihdr[11] = 0;
    ihdr[12] = 0;
    o = chunk(out, o, "IHDR", ihdr, 13);
    o = chunk(out, o, "IDAT", z, q);
    o = chunk(out, o, "IEND", new byte[0], 0);
    return out;
  }

  private static void put32(byte[] b, int i, int v) {
    b[i] = (byte) (v >>> 24);
    b[i + 1] = (byte) (v >>> 16);
    b[i + 2] = (byte) (v >>> 8);
    b[i + 3] = (byte) v;
  }

  private static int chunk(byte[] out, int o, String type, byte[] data, int len) {
    put32(out, o, len);
    o += 4;
    int start = o;
    for (int i = 0; i < 4; i++) out[o++] = (byte) type.charAt(i);
    System.arraycopy(data, 0, out, o, len);
    o += len;
    put32(out, o, crc(out, start, len + 4));
    return o + 4;
  }

  private static int crc(byte[] b, int off, int len) {
    if (crcTable == null) {
      crcTable = new int[256];
      for (int n = 0; n < 256; n++) {
        int c = n;
        for (int k = 0; k < 8; k++) c = (c & 1) != 0 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1;
        crcTable[n] = c;
      }
    }
    int c = 0xFFFFFFFF;
    for (int i = off; i < off + len; i++) c = crcTable[(c ^ b[i]) & 0xFF] ^ (c >>> 8);
    return c ^ 0xFFFFFFFF;
  }
}
