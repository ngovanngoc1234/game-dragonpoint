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
4. Phat qua TestFlight tren Mac: `./gradlew ios:createIPA`, tai file .ipa len App Store Connect bang ung dung Transporter.

### TestFlight khong can may Mac (GitHub Actions)
Quy trinh `.github/workflows/ios-testflight.yml` build tren may Mac ao cua GitHub (macos-26, Xcode 26), tu tao chung chi
Apple Distribution + provisioning profile tam bang khoa API, ky, tai len TestFlight roi thu hoi chung chi tam
(`ios/fastlane/Fastfile`). Lam mot lan:
1. Tham gia Apple Developer Program. Trong App Store Connect > Users and Access > Integrations > App Store Connect API:
   tao khoa quyen **Admin**, ghi Issuer ID, Key ID, tai file `AuthKey_XXXX.p8` (chi tai duoc 1 lan).
2. App Store Connect > Apps > (+) New App: iOS, ten "Long Tinh", bundle id `vn.longtinh.mobile`
   (chua co trong danh sach thi chay quy trinh mot lan, no tu dang ky bundle id roi bao loi, sau do tao app).
3. GitHub repo > Settings > Secrets and variables > Actions, them: `ASC_KEY_ID`, `ASC_ISSUER_ID`,
   `ASC_KEY_P8` (base64 cua file .p8: PowerShell `[Convert]::ToBase64String([IO.File]::ReadAllBytes("AuthKey_XXXX.p8"))`),
   `LT_SERVER` (IP_CONG_KHAI:7000).
4. Tao ban nhap Release ten `ios-assets` (Releases > Draft a new release, KHONG bam Publish) va dinh kem:
   `android-assets.zip` (PowerShell: `Compress-Archive mobile\android\assets\* android-assets.zip`) va
   `client/LongTinh_DangNhap.jar`. Cap nhat lai hai tep nay moi khi anh HD / jar game doi.
5. Actions > iOS TestFlight > Run workflow. Khoang 20-40 phut sau ban moi hien trong TestFlight
   (so build = so lan chay). File .ipa cung duoc giu 7 ngay trong muc Artifacts cua lan chay.

Ghi chu ky thuat:
- iOS chay bang RoboVM/MobiVM 3.0.2 (`robovmVersion`) voi libGDX `iosGdxVersion` 1.14.2 (Apple bat buoc Xcode 26 tu 28/04/2026);
  Android/desktop van dung `gdxVersion`. `-PnoAndroid` bo module Android khi chi build iOS.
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
