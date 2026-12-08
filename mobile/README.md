# Long Tinh di dong (Android APK + iOS)

Code game J2ME (`source/client_src`) chay nguyen tren lop nen libGDX (`core/`).
Cac nen: `desktop/` (thu nhanh tren Windows), `android/` (APK), `ios/` (iPhone/iPad, chi build tren Mac).

## 0. Cach nhanh (Windows): CapNhatAPK.bat va MayAo.bat (o thu muc goc repo)

- `CapNhatAPK.bat`: build APK tu code hien tai, chep vao `mobile/apk/LongTinh.apk` (giu 5 ban co ngay gio),
  cai len may ao/dien thoai dang ket noi (chua co thi hoi bat may ao) va mo game.
  Tham so: `-Clean` build sach, `-Pack` dong goi lai anh HD, `-Pull` keo code moi tu GitHub, `-Server IP:7000`.
- `MayAo.bat`: menu bat/tat may ao Android, cai lai APK, mo game, cap nhat APK.
- Logic nam trong `tools/QuanLyAPK.ps1` (tu tim Android SDK, Java cua Android Studio).

## 1. Chuan bi anh (mot lan, va moi khi anh HD doi)

```
python tools/pack_android_assets.py
```
Ghi vao `mobile/android/assets/` (anh HD x2 nen 256 mau, bo giao dien, phong chu). Ban iOS dung chung thu muc nay.

## 2. APK Android (Windows)

```
cd mobile
gradlew assembleDebug -Pserver=IP_MAY_CHU:7000
```
Ra `android/build/outputs/apk/debug/android-debug.apk`.

Tham so them:
- `-Ptheme=modern` (mac dinh) / `-Ptheme=pixel` / `-Ptheme=default`: bo giao dien trong `hdclient/assets-hd/ui/`.
- `-PversionCode=2 -PversionName=0.2`: tang moi lan phat ban moi, de dien thoai cai de len ban cu.

### Ky APK bang khoa co dinh (nen lam truoc khi gui cho ban be)
Khoa debug khac nhau tren moi may, nen ban build tu may khac se khong cai de len duoc. Tao khoa rieng mot lan:
```
keytool -genkeypair -v -keystore C:\Users\Admin\longtinh-release.jks -alias longtinh -keyalg RSA -keysize 2048 -validity 10000
```
Tao `mobile/keystore.properties` (da nam trong .gitignore, KHONG dua len git):
```
storeFile=C:/Users/Admin/longtinh-release.jks
storePassword=...
keyAlias=longtinh
keyPassword=...
```
Roi build ban phat hanh: `gradlew assembleRelease -Pserver=IP:7000 -PversionCode=2`.
Giu file .jks va mat khau can than: mat khoa thi nguoi choi phai go ban cu moi cai duoc ban moi.

## 3. iOS (bat buoc may Mac + Xcode)

Can: macOS, Xcode, JDK 17+, tai khoan Apple Developer (99 USD/nam) de cai len may that va phat qua TestFlight.
Module `ios/` chi duoc nap khi chay tren Mac (hoac them `-PwithIos`).

1. Chep ca repo sang Mac, chay buoc 1 (anh) tren Mac hoac chep san `mobile/android/assets/`.
2. Thu tren may ao: `./gradlew ios:launchIPhoneSimulator -Pserver=IP:7000`
3. Cai len iPhone that: dien `robovm.iosSignIdentity` va `robovm.iosProvisioningProfile` trong `ios/build.gradle`
   (ten lay tu Xcode > Settings > Accounts), roi `./gradlew ios:launchIOSDevice`.
4. Phat qua TestFlight: `./gradlew ios:createIPA`, tai file .ipa len App Store Connect bang ung dung Transporter.

Ghi chu ky thuat:
- iOS chay bang RoboVM/MobiVM (`robovmVersion` trong `gradle.properties`, khop libGDX 1.13.1). Neu Xcode moi bao loi,
  nang ca `gdxVersion` (1.14.x) va `robovmVersion` (2.3.26 hoac 3.0.x) cung luc.
- `core` bien dich muc Java 8 va chi dung API co trong RoboVM (da kiem tra bien dich voi robovm-rt 2.3.22).
- Dia chi may chu cho iOS cung qua `-Pserver=IP:7000`; may chu dung TCP thuong nen Info.plist cho phep ket noi khong TLS.

## 4. Desktop (thu nhanh)
```
gradlew desktop:run -Pjvm="-Dlt.theme=modern -Dlt.fontpx=16 -Dlt.minw=900 -Dlt.minh=420"
```

## Bo giao dien
`hdclient/assets-hd/ui/modern/`: bo mac dinh cho APK/iOS (tao bang `python tools/gen_theme_modern.py`). `pixel/`: Kenney UI Pack - Pixel Adventure (CC0, 2024).
- `-PfontPx=16` (mac dinh, nhu desktop); `-PfontPx=18` cho chu to hon.
`filter=nearest` trong theme.properties de anh diem anh phong to van net.
