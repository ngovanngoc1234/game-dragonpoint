Tep cho quy trinh iOS TestFlight (.github/workflows/ios-testflight.yml), chia nho <50 MB vi GitHub chan tep >100 MB.
Ghep lai: cat android-assets.zip.part* > android-assets.zip ; cat LongTinh_DangNhap.jar.part* > LongTinh_DangNhap.jar ; sha256sum -c SHA256SUMS
- android-assets.zip = noi dung mobile/android/assets (python tools/pack_android_assets.py)
- LongTinh_DangNhap.jar = client/LongTinh_DangNhap.jar
Cap nhat: thay cac phan va SHA256SUMS bang commit moi (git commit --amend + force push de repo khong phinh to).
