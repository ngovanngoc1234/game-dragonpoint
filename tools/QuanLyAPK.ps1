# Quan ly ban APK Long Tinh: cap nhat code -> build APK -> cai len may ao/dien thoai, bat/tat may ao Android.
# Chay qua CapNhatAPK.bat (cap nhat + cai) hoac MayAo.bat (menu may ao). Hoac goi thang:
#   QuanLyAPK.ps1 -Action Menu | Update | Install | Launch | EmuStart | EmuStop | Devices
#   QuanLyAPK.ps1 -Action Update -Clean -Pack -Server 192.168.1.5:7000 -Pull
[CmdletBinding()]
param(
    [ValidateSet("Menu", "Update", "Install", "Launch", "EmuStart", "EmuStop", "Devices")]
    [string]$Action = "Menu",
    [switch]$Clean,          # xoa ban build cu truoc khi build (cham hon, chac chan sach)
    [switch]$Pack,           # dong goi lai toan bo anh HD (tools/pack_android_assets.py), chi can khi anh HD doi
    [switch]$Pull,           # keo code moi nhat cua nhanh hien tai tu GitHub truoc khi build
    [string]$Server = "",    # dia chi may chu cho APK, vd 192.168.1.5:7000 (mac dinh: trong mobile/android/build.gradle)
    [string]$Avd = ""        # ten may ao (mac dinh: may ao dau tien)
)

# "Continue": PowerShell 5.1 coi chu adb in ra stderr la loi neu de "Stop"
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$Root    = Split-Path $PSScriptRoot -Parent
$Mobile  = Join-Path $Root "mobile"
$ApkOut  = Join-Path $Mobile "android\build\outputs\apk\debug\android-debug.apk"
$ApkDir  = Join-Path $Mobile "apk"
$Package = "vn.longtinh.mobile"

function Say([string]$m, [string]$c = "Gray") { Write-Host $m -ForegroundColor $c }
function Fail([string]$m) { throw "LOI: $m" }

function Find-Sdk {
    $c = @()
    $lp = Join-Path $Mobile "local.properties"
    if (Test-Path $lp) {
        $l = Get-Content $lp | Where-Object { $_ -match '^sdk\.dir=' } | Select-Object -First 1
        if ($l) { $c += ($l -replace '^sdk\.dir=', '' -replace '\\:', ':' -replace '\\\\', '\') }
    }
    if ($env:ANDROID_HOME) { $c += $env:ANDROID_HOME }
    if ($env:ANDROID_SDK_ROOT) { $c += $env:ANDROID_SDK_ROOT }
    $c += (Join-Path $env:LOCALAPPDATA "Android\Sdk")
    foreach ($p in $c) { if ($p -and (Test-Path (Join-Path $p "platform-tools\adb.exe"))) { return $p } }
    Fail "Khong tim thay Android SDK. Cai Android Studio (co SDK) roi chay lai."
}
$Sdk = Find-Sdk
$Adb = Join-Path $Sdk "platform-tools\adb.exe"
$Emu = Join-Path $Sdk "emulator\emulator.exe"

function Find-Java {
    $c = @("C:\Program Files\Android\Android Studio\jbr", $env:JAVA_HOME)
    foreach ($p in $c) { if ($p -and (Test-Path (Join-Path $p "bin\java.exe"))) { return $p } }
    Fail "Khong tim thay Java cho Gradle (Android Studio\jbr hoac JAVA_HOME)."
}

function Get-Devices {
    $out = & $Adb devices 2>$null
    $out | Select-Object -Skip 1 | Where-Object { $_ -match '\tdevice$' } | ForEach-Object { ($_ -split "`t")[0] }
}

function Get-AvdName {
    if ($Avd) { return $Avd }
    if (-not (Test-Path $Emu)) { Fail "Chua cai Android Emulator (Android Studio > SDK Manager > Android Emulator)." }
    $list = & $Emu -list-avds 2>$null | Where-Object { $_ -and $_ -notmatch '^INFO' }
    if (-not $list) { Fail "Chua co may ao nao. Tao trong Android Studio > Device Manager." }
    return @($list)[0]
}

function Start-Emulator {
    $d = Get-Devices | Where-Object { $_ -like "emulator-*" }
    if ($d) { Say "May ao dang chay: $($d -join ', ')" Green; return }
    $name = Get-AvdName
    Say "Dang bat may ao '$name'..." Cyan
    Start-Process -FilePath $Emu -ArgumentList @("-avd", $name, "-no-snapshot-save", "-no-boot-anim") -WindowStyle Normal | Out-Null
    & $Adb wait-for-device | Out-Null
    $t = 0
    while ($t -lt 240) {
        $b = (& $Adb shell getprop sys.boot_completed 2>$null) -join ""
        if ($b.Trim() -eq "1") { Say "May ao da san sang ($t giay)." Green; return }
        Start-Sleep 3; $t += 3
    }
    Fail "May ao khoi dong qua 4 phut chua xong. Xem cua so may ao."
}

function Stop-Emulator {
    $d = Get-Devices | Where-Object { $_ -like "emulator-*" }
    if (-not $d) { Say "Khong co may ao nao dang chay." Yellow; return }
    foreach ($s in $d) { Say "Tat $s..." Cyan; & $Adb -s $s emu kill 2>$null | Out-Null }
    Start-Sleep 3
    Get-Process -Name "qemu-system-*" -ErrorAction SilentlyContinue | ForEach-Object {
        try { Stop-Process -Id $_.Id -Force -ErrorAction Stop } catch {}
    }
    Say "Da tat may ao." Green
}

function Pick-Device {
    $d = @(Get-Devices)
    if ($d.Count -eq 0) {
        Say "Chua co may ao/dien thoai nao ket noi." Yellow
        $a = Read-Host "Bat may ao ngay bay gio? (C/k)"
        if ($a -eq "" -or $a -match '^[cCyY]') { Start-Emulator; $d = @(Get-Devices) } else { Fail "Khong co thiet bi de cai." }
    }
    if ($d.Count -eq 1) { return $d[0] }
    Say "Co nhieu thiet bi:" Cyan
    for ($i = 0; $i -lt $d.Count; $i++) { Say "  $($i + 1). $($d[$i])" }
    $n = Read-Host "Chon so"
    return $d[[int]$n - 1]
}

function Install-Apk([string]$apk) {
    if (-not (Test-Path $apk)) { Fail "Chua co file APK: $apk. Chay 'Cap nhat APK' truoc." }
    $dev = Pick-Device
    Say "Cai $([IO.Path]::GetFileName($apk)) len $dev..." Cyan
    & $Adb -s $dev shell pm trim-caches 2G 2>$null | Out-Null   # may ao hay day bo nho -> cai loi am tham
    $r = (& $Adb -s $dev install -r $apk 2>&1) -join "`n"
    if ($r -notmatch 'Success') {
        Say $r Yellow
        if ($r -match 'INSTALL_FAILED_UPDATE_INCOMPATIBLE') {
            Say "Ban cu ky bang khoa khac: go ban cu (mat du lieu luu tren may) roi cai lai..." Yellow
            & $Adb -s $dev uninstall $Package | Out-Null
            $r = (& $Adb -s $dev install $apk 2>&1) -join "`n"
        }
        if ($r -notmatch 'Success') { Fail "Cai APK khong thanh cong." }
    }
    Say "Da cai xong." Green
    Launch-Game $dev
}

function Launch-Game([string]$dev = "") {
    if (-not $dev) { $dev = Pick-Device }
    & $Adb -s $dev shell am force-stop $Package 2>$null | Out-Null
    & $Adb -s $dev shell monkey -p $Package -c android.intent.category.LAUNCHER 1 2>$null | Out-Null
    Say "Da mo game tren $dev." Green
}

function Update-Apk {
    Push-Location $Root
    try {
        if ($Pull) {
            Say "Keo code moi nhat..." Cyan
            $dirty = git status --porcelain --untracked-files=no
            if ($dirty) { Say "Co file dang sua chua commit, bo qua buoc keo code (de khong mat thay doi)." Yellow }
            else { git pull --ff-only; if ($LASTEXITCODE -ne 0) { Fail "git pull khong thanh cong." } }
        }
        $assets = Join-Path $Mobile "android\assets\assets-hd"
        if ($Pack -or -not (Test-Path (Join-Path $assets "index.tsv"))) {
            Say "Dong goi anh HD cho APK (lau vai phut)..." Cyan
            python (Join-Path $Root "tools\pack_android_assets.py")
            if ($LASTEXITCODE -ne 0) { Fail "Dong goi anh khong thanh cong." }
        }
        # bo giao dien (theme) thay doi thuong xuyen: chep lai moi lan (nhanh)
        $ui = Join-Path $assets "ui"
        New-Item -ItemType Directory -Force $ui | Out-Null
        robocopy (Join-Path $Root "hdclient\assets-hd\ui") $ui /E /NFL /NDL /NJH /NJS /NP | Out-Null

        $env:JAVA_HOME = Find-Java
        $tasks = @()
        if ($Clean) { $tasks += "clean" }
        $tasks += ":android:assembleDebug"
        $gp = @()
        if ($Server) { $gp += "-Pserver=$Server" }
        Say "Build APK ($($tasks -join ' '))... lan dau co the mat 5-10 phut." Cyan
        Push-Location $Mobile
        try {
            & .\gradlew.bat @tasks @gp --offline -q
            if ($LASTEXITCODE -ne 0) {
                Say "Build offline loi, thu lai co mang..." Yellow
                & .\gradlew.bat @tasks @gp -q
            }
            if ($LASTEXITCODE -ne 0) { Fail "Build APK khong thanh cong (xem loi o tren)." }
        } finally { Pop-Location }

        New-Item -ItemType Directory -Force $ApkDir | Out-Null
        $stamp = Get-Date -Format "yyyyMMdd_HHmm"
        $dst = Join-Path $ApkDir "LongTinh_$stamp.apk"
        Copy-Item $ApkOut $dst -Force
        Copy-Item $ApkOut (Join-Path $ApkDir "LongTinh.apk") -Force
        # chi giu 5 ban gan nhat
        Get-ChildItem $ApkDir -Filter "LongTinh_*.apk" | Sort-Object LastWriteTime -Descending | Select-Object -Skip 5 | Remove-Item -Force
        $mb = [math]::Round((Get-Item $dst).Length / 1MB)
        Say "APK moi: $dst ($mb MB)" Green
        Say "         (ban moi nhat luon o $ApkDir\LongTinh.apk)" Gray
        Install-Apk $dst
    } finally { Pop-Location }
}

function Show-Devices {
    $d = @(Get-Devices)
    if ($d.Count -eq 0) { Say "Khong co may ao/dien thoai nao ket noi." Yellow } else { Say "Thiet bi: $($d -join ', ')" Green }
}

function Show-Menu {
    while ($true) {
        Write-Host ""
        Say "===== QUAN LY APK LONG TINH =====" Cyan
        Show-Devices
        Say " 1. Cap nhat APK (build ban moi + cai + mo game)"
        Say " 2. Cap nhat APK, build sach tu dau (clean)"
        Say " 3. Cai lai APK vua build (khong build)"
        Say " 4. Bat may ao"
        Say " 5. Tat may ao"
        Say " 6. Mo game tren may ao/dien thoai"
        Say " 0. Thoat"
        $c = Read-Host "Chon"
        try {
            switch ($c) {
                "1" { Update-Apk }
                "2" { $script:Clean = $true; Update-Apk; $script:Clean = $false }
                "3" { Install-Apk (Join-Path $ApkDir "LongTinh.apk") }
                "4" { Start-Emulator }
                "5" { Stop-Emulator }
                "6" { Launch-Game }
                "0" { return }
                default { Say "Chon 0-6." Yellow }
            }
        } catch { Say "$_" Red }
    }
}

try {
    switch ($Action) {
        "Menu"     { Show-Menu }
        "Update"   { Update-Apk }
        "Install"  { Install-Apk (Join-Path $ApkDir "LongTinh.apk") }
        "Launch"   { Launch-Game }
        "EmuStart" { Start-Emulator; Launch-Game }
        "EmuStop"  { Stop-Emulator }
        "Devices"  { Show-Devices }
    }
} catch {
    Say "$_" Red
    exit 1
}
exit 0
