[CmdletBinding()]
param(
    # Mo thang mot nhom: Main (menu chinh) | Server | PhienBan | HeThong | HuongDan
    [ValidateSet("Main", "Server", "PhienBan", "HeThong", "HuongDan")]
    [string]$Nhom = "Main"
)

# Trung tam quan ly game Long Tinh: gom moi cong cu quan ly vao mot menu, chia 3 nhom + Huong dan.
#   1. Quan ly SERVER       : bat/tat/khoi dong lai, trang thai, log, cap nhat code server, kiem tra, nap nhan vat
#   2. Quan ly PHIEN BAN    : so phien ban APK, build APK, may ao/dien thoai, keo code moi, build client PC
#   3. Quan ly HE THONG     : database, token bi mat, sao luu, doi IP, don rac, kiem tra moi truong
#   4. HUONG DAN            : giai thich tung chuc nang, thu tu cai dat lan dau, xu ly loi hay gap
# File nay KHONG chua logic rieng: moi chuc nang goi lai script cu trong tools\ hoac file .bat o thu muc goc,
# nen cac file .bat cu van dung binh thuong nhu truoc.
# Trong moi menu: go so de chay, go "h" + so (vd h3) de xem huong dan muc do, "h" de xem huong dan ca nhom.
# File nay chi dung ky tu ASCII de Windows PowerShell 5.1 doc dung (file khong co BOM).

$ErrorActionPreference = "Continue"
try { [Console]::OutputEncoding = [Text.Encoding]::UTF8 } catch { }

$Root = Split-Path -Parent $PSScriptRoot
$Tools = $PSScriptRoot
$ServerRoot = Join-Path $Root "server"
$ApkDir = Join-Path $Root "mobile\apk"
$VerFile = Join-Path $Root "mobile\version.properties"

# ------------------------------------------------------------------ tien ich

function Say([string]$m, [string]$c = "Gray") { Write-Host $m -ForegroundColor $c }

function Wait-Enter { Write-Host ""; Read-Host "Nhan Enter de quay lai menu" | Out-Null }

# Chay mot script PowerShell trong tools\ o tien trinh con (loi / exit cua no khong lam tat menu nay)
function Invoke-Ps([string]$script, [string[]]$arguments = @()) {
    $path = Join-Path $Tools $script
    if (-not (Test-Path -LiteralPath $path)) { Say "Khong thay $path" Red; return }
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File $path @arguments
    if ($LASTEXITCODE -ne 0) { Say "(ket thuc voi ma loi $LASTEXITCODE - xem thong bao o tren)" Yellow }
}

# Chay mot file .bat (duong dan tuong doi so voi thu muc goc). -NewWindow: mo cua so rieng, khong cho.
function Invoke-Bat([string]$bat, [switch]$NewWindow) {
    $path = Join-Path $Root $bat
    if (-not (Test-Path -LiteralPath $path)) { Say "Khong thay $path" Red; return }
    if ($NewWindow) {
        Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "`"$path`"" -WorkingDirectory (Split-Path -Parent $path) | Out-Null
        Say "Da mo $bat trong cua so rieng." Green
    } else {
        & $path
    }
}

function Read-ApkVersion {
    $v = @{ Name = "chua co"; Code = 0 }
    if (Test-Path $VerFile) {
        foreach ($l in Get-Content $VerFile) {
            if ($l -match '^\s*versionName\s*=\s*(.+?)\s*$') { $v.Name = $Matches[1] }
            if ($l -match '^\s*versionCode\s*=\s*(\d+)\s*$') { $v.Code = [int]$Matches[1] }
        }
    }
    return $v
}

function Test-ServerRunning {
    try {
        $p = Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'" -ErrorAction Stop |
            Where-Object { $_.CommandLine -match 'hero\.entrance\.R_HeroStart' }
        return [bool]$p
    } catch { return $false }
}

function Find-Tool([string]$exe, [string[]]$extraDirs = @()) {
    $cmd = Get-Command $exe -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cmd) { return $cmd.Source }
    foreach ($d in $extraDirs) {
        if ($d -and (Test-Path $d)) {
            $f = Get-ChildItem -Path $d -Recurse -Filter $exe -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($f) { return $f.FullName }
        }
    }
    return $null
}

# ------------------------------------------------------------------ chuc nang them (chi doc / goi lai cong cu)

function Show-VersionInfo {
    $v = Read-ApkVersion
    Say "Phien ban APK hien tai : $($v.Name)  (versionCode $($v.Code))" Cyan
    Say "File phien ban         : $VerFile"
    if (Test-Path $ApkDir) {
        $apks = @(Get-ChildItem $ApkDir -Filter "LongTinh_*.apk" | Sort-Object LastWriteTime -Descending)
        if ($apks.Count -gt 0) {
            Say "Cac ban APK da build (giu 5 ban gan nhat) trong $ApkDir :"
            foreach ($a in $apks) { Say ("  {0,-24} {1,6:N1} MB   {2}" -f $a.Name, ($a.Length / 1MB), $a.LastWriteTime.ToString("dd/MM/yyyy HH:mm")) }
        } else { Say "Chua co file APK nao trong $ApkDir." Yellow }
    } else { Say "Chua build APK lan nao (chua co thu muc mobile\apk)." Yellow }

    $git = Get-Command git -ErrorAction SilentlyContinue
    if ($git) {
        Push-Location $Root
        try {
            $branch = git rev-parse --abbrev-ref HEAD 2>$null
            if ($LASTEXITCODE -eq 0) {
                Say ""
                Say "Ma nguon (git): nhanh $branch" Cyan
                git log -5 --format="  %h  %ad  %s" --date=format:"%d/%m %H:%M" 2>$null
                $dirty = @(git status --porcelain --untracked-files=no 2>$null)
                if ($dirty.Count -gt 0) { Say "  Co $($dirty.Count) file dang sua chua commit." Yellow }
                else { Say "  Khong co file dang sua." }
            }
        } finally { Pop-Location }
    }
}

function Invoke-GitPull {
    $git = Get-Command git -ErrorAction SilentlyContinue
    if (-not $git) { Say "Chua cai Git (https://git-scm.com). Khong keo code duoc." Red; return }
    Push-Location $Root
    try {
        $dirty = @(git status --porcelain --untracked-files=no 2>$null)
        if ($dirty.Count -gt 0) {
            Say "Co $($dirty.Count) file dang sua chua commit; KHONG keo code de tranh mat thay doi:" Yellow
            $dirty | Select-Object -First 15 | ForEach-Object { Say "  $_" Yellow }
            return
        }
        Say "Keo code moi nhat cua nhanh $(git rev-parse --abbrev-ref HEAD)..." Cyan
        git pull --ff-only
        if ($LASTEXITCODE -ne 0) { Say "git pull khong thanh cong (xem loi o tren)." Red; return }
        Say "Xong. Neu code server doi: Quan ly server -> Cap nhat code. Neu code game doi: build lai APK." Green
    } finally { Pop-Location }
}

function Invoke-ApkWithVersion {
    $cur = Read-ApkVersion
    $v = Read-Host "Nhap so phien ban moi (hien tai $($cur.Name), vd 2.0; Enter de huy)"
    if ([string]::IsNullOrWhiteSpace($v)) { return }
    Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Update", "-Version", $v.Trim())
}

function Invoke-ApkWithServer {
    $s = Read-Host "Nhap dia chi may chu dang nhap cho APK (vd 192.168.1.5:7000; Enter de huy)"
    if ([string]::IsNullOrWhiteSpace($s)) { return }
    Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Update", "-Server", $s.Trim())
}

function Open-HdClient {
    $build = Join-Path $Root "hdclient\build\runtime"
    if (-not (Test-Path $build)) {
        Say "Client HD tren may tinh chua duoc build (thieu hdclient\build). Xem hdclient\build.sh." Yellow
        return
    }
    Invoke-Bat "hdclient\LongTinhHD.bat"
}

function Invoke-InitToken {
    Invoke-Ps "CauHinhBiMat.ps1" @("-InitAdminToken", $ServerRoot)
    $cfg = Join-Path $ServerRoot "conf\gateway.local.properties"
    if (Test-Path $cfg) { Say "Token quan tri nam trong $cfg (dong topup_admin_token). Khong dua file nay len git." Green }
}

function Show-SecretStatus {
    Say "Kiem tra file cau hinh bi mat (khong co tren git, tao boi CaiDat_Database.bat):" Cyan
    foreach ($f in @("conf\server.xml", "service\gm.xml", "service\share.xml", "conf\gateway.local.properties")) {
        $p = Join-Path $ServerRoot $f
        if (Test-Path $p) { Say "  [CO]    server\$f" Green } else { Say "  [THIEU] server\$f" Red }
    }
    Say "Thieu file XML -> chay 'Cai dat / cap nhat database' (chon Enter = giu du lieu)."
    Say "Thieu gateway.local.properties -> chay 'Tao / kiem tra token quan tri'."
}

function Show-Environment {
    Say "Kiem tra phan mem can cho game:" Cyan
    $mysqlDirs = @("$env:ProgramFiles\MySQL", "C:\xampp\mysql\bin", "C:\laragon\bin\mysql", "C:\wamp64\bin\mysql")
    $sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { Join-Path $env:LOCALAPPDATA "Android\Sdk" }
    $items = @(
        @{ N = "Java (chay server)";           P = (Find-Tool "java.exe");                          Can = "Server, client" },
        @{ N = "JDK javac (cap nhat code)";    P = (Find-Tool "javac.exe" @("$env:ProgramFiles\Java", "$env:ProgramFiles\Eclipse Adoptium")); Can = "Cap nhat code server" },
        @{ N = "MySQL mysql.exe";              P = (Find-Tool "mysql.exe" $mysqlDirs);              Can = "Cai dat database" },
        @{ N = "MySQL mysqldump.exe";          P = (Find-Tool "mysqldump.exe" $mysqlDirs);          Can = "Sao luu du lieu" },
        @{ N = "Android adb.exe";              P = (Find-Tool "adb.exe" @((Join-Path $sdk "platform-tools"))); Can = "APK, may ao" },
        @{ N = "Python";                       P = (Find-Tool "python.exe");                        Can = "Dong goi anh HD cho APK" },
        @{ N = "Git";                          P = (Find-Tool "git.exe");                           Can = "Keo code moi" }
    )
    foreach ($i in $items) {
        if ($i.P) { Say ("  [CO]    {0,-28} {1}" -f $i.N, $i.P) Green }
        else { Say ("  [THIEU] {0,-28} (can cho: {1})" -f $i.N, $i.Can) Yellow }
    }
    Say ""
    Say ("Server game: " + $(if (Test-ServerRunning) { "DANG CHAY" } else { "dang dung" }))
    try {
        $drive = Get-PSDrive -Name (Split-Path -Qualifier $Root).TrimEnd(':') -ErrorAction Stop
        Say ("O dia {0}: con trong {1:N1} GB" -f $drive.Name, ($drive.Free / 1GB))
    } catch { }
    $ips = [System.Net.Dns]::GetHostAddresses([System.Net.Dns]::GetHostName()) |
        Where-Object { $_.AddressFamily -eq 'InterNetwork' } | ForEach-Object { $_.IPAddressToString }
    Say ("IP may nay (cho dien thoai / may khac trong LAN): " + ($ips -join ', '))
}

function Open-Folder([string]$rel) {
    $p = Join-Path $Root $rel
    if (-not (Test-Path $p)) { New-Item -ItemType Directory -Force $p | Out-Null }
    Start-Process explorer.exe $p | Out-Null
}

# ------------------------------------------------------------------ dinh nghia menu
# Moi muc: Ten (hien tren menu), Help (huong dan chi tiet), Run (viec can lam), NoWait (file .bat tu dung "pause" roi).

$MenuServer = @{
    Kind = "Server"
    Title = "QUAN LY SERVER"
    Intro = "Bat / tat / theo doi game server (cong game 6751, dang nhap 7000, quan tri 999) va cap nhat code server."
    Items = @(
        @{ Ten = "Khoi dong server (chay an, ghi log)"; Run = { Invoke-Ps "QuanLyServer.ps1" @("-Action", "Start") }
           Help = "Mo server o che do chay an (khong can de cua so mo). Log ghi vao server\log\console.log.`nCho toi khi 3 cong 6751/7000/999 mo (toi da 3 phut). Khong mo them neu server da chay." },
        @{ Ten = "Dung server an toan (luu nhan vat)"; Run = { Invoke-Ps "QuanLyServer.ps1" @("-Action", "Stop") }
           Help = "Gui lenh tat qua trang quan tri (http://127.0.0.1:999/admin/shutdown, kem token) -> server luu nhan vat roi moi tat.`nNeu server khong nhan lenh (ban cu / sai token) se buoc dung. Nen dung truoc khi tat may, sao luu, nap nhan vat." },
        @{ Ten = "Khoi dong lai server"; Run = { Invoke-Ps "QuanLyServer.ps1" @("-Action", "Restart") }
           Help = "= Dung an toan + Khoi dong. Dung sau khi sua file cau hinh trong server\conf." },
        @{ Ten = "Cap nhat code server (compat + ext + login)"; Run = { Invoke-Ps "QuanLyServer.ps1" @("-Action", "Update") }
           Help = "Bien dich source\compat_src, server_ext_src, login_src (can JDK co javac). Loi bien dich -> dung lai, server khong bi tat.`nThanh cong -> dung server an toan, sao luu jar cu vao server\lib_backup (giu 5 ban), thay jar moi, khoi dong lai;`nserver khong len -> tu khoi phuc jar cu. (= CapNhatMaNguon.bat)" },
        @{ Ten = "Xem trang thai server"; Run = { Invoke-Ps "QuanLyServer.ps1" @("-Action", "Status") }
           Help = "Cho biet server dang chay hay dung, PID, RAM, cac cong 6751/6752/7000/999/10002 mo hay dong, trang quan tri co tra loi khong." },
        @{ Ten = "Xem log (40 dong cuoi)"; Run = { Invoke-Ps "QuanLyServer.ps1" @("-Action", "Log") }
           Help = "In 40 dong cuoi cua server\log\console.log (chi co khi server mo bang muc 1). Lan chay truoc: console.prev.log." },
        @{ Ten = "Chay server trong cua so rieng (ChayServer.bat)"; Run = { Invoke-Bat "ChayServer.bat" -NewWindow }
           Help = "Cach cu: mo cua so den hien log truc tiep. Tat an toan bang Ctrl+C trong cua so do.`nChi dung MOT trong hai cach (muc 1 hoac muc nay); ChayServer.bat tu bao neu server dang chay roi." },
        @{ Ten = "Kiem tra server bang client gia lap"; Run = { Invoke-Bat "KiemTra_Server.bat" }; NoWait = $true
           Help = "Client gia lap tu dang nhap -> tao nhan vat -> vao game -> di chuyen, roi thu tai khoan rubi.`nServer phai dang chay. Neu bao loi o buoc nao thi phan do cua server co van de. (= KiemTra_Server.bat)" },
        @{ Ten = "Nap lai 3 nhan vat Rubi (cap toi da)"; Run = { Invoke-Bat "NapNhanVatRubi.bat" }; NoWait = $true
           Help = "Chay db\16_rubi_3_nhan_vat_max.sql vao database: tra 3 nhan vat cua tai khoan rubi ve trang thai cap toi da.`nPHAI dung server truoc (muc 2). Ghi de tien trinh hien tai cua 3 nhan vat nay. (= NapNhanVatRubi.bat)" },
        @{ Ten = "Mo trang quan tri (trinh duyet)"; Run = { Start-Process "http://127.0.0.1:999/admin" | Out-Null; Say "Da mo http://127.0.0.1:999/admin" Green }
           Help = "Trang quan tri / nap diem chi mo duoc tren chinh may chu (localhost). Dang nhap bang token topup_admin_token`ntrong server\conf\gateway.local.properties. Khong mo cong 999 ra Internet." }
    )
}

$MenuPhienBan = @{
    Kind = "PhienBan"
    Title = "QUAN LY PHIEN BAN & BUILD"
    Intro = "So phien ban APK, build APK, may ao / dien thoai, keo code moi tu GitHub, build client tren may tinh."
    Items = @(
        @{ Ten = "Xem phien ban hien tai + lich su build"; Run = { Show-VersionInfo }
           Help = "Hien so phien ban APK (mobile\version.properties), cac file APK da build trong mobile\apk (giu 5 ban gan nhat),`nnhanh git dang dung, 5 commit gan nhat va so file dang sua chua commit." },
        @{ Ten = "Cap nhat APK: tang 0.1 phien ban, build, cai, mo game"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Update") }
           Help = "Build APK tu code hien tai, so phien ban tu tang 0.1 (vd 1.5 -> 1.6), luu thanh mobile\apk\LongTinh_<ban>.apk`nva mobile\apk\LongTinh.apk, roi cai len may ao/dien thoai dang ket noi va mo game. (= CapNhatAPK.bat)" },
        @{ Ten = "Build APK voi so phien ban tu chon"; Run = { Invoke-ApkWithVersion }
           Help = "Giong muc 2 nhung ban tu nhap so phien ban (vd nhay len 2.0 khi co thay doi lon)." },
        @{ Ten = "Build lai APK, GIU nguyen so phien ban"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Update", "-KeepVersion") }
           Help = "Build lai ma khong tang so phien ban (vd vua sua loi nho cho ban dang test)." },
        @{ Ten = "Build APK sach tu dau (clean + dong goi lai anh HD)"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Update", "-Clean", "-Pack") }
           Help = "Xoa ban build cu va dong goi lai toan bo anh HD (can Python). Cham hon nhieu; dung khi build thuong bi loi la`nhoac vua doi anh trong client_hd / hdclient\assets-hd." },
        @{ Ten = "Build APK tro toi IP may chu khac"; Run = { Invoke-ApkWithServer }
           Help = "Dung khi choi tren dien thoai that trong mang LAN: nhap IP:7000 cua may chay server (xem IP o Quan ly he thong -> Kiem tra moi truong)." },
        @{ Ten = "Cai lai APK vua build (khong build)"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Install") }
           Help = "Cai mobile\apk\LongTinh.apk len thiet bi dang ket noi, khong build lai." },
        @{ Ten = "May ao Android: bat + mo game"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "EmuStart") }
           Help = "Bat may ao Android (AVD dau tien trong Android Studio), doi khoi dong xong roi mo game." },
        @{ Ten = "May ao Android: tat"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "EmuStop") }
           Help = "Tat may ao dang chay (giai phong RAM)." },
        @{ Ten = "Mo game tren may ao / dien thoai"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Launch") }
           Help = "Mo app Long Tinh tren thiet bi dang ket noi (khong cai lai)." },
        @{ Ten = "Xem thiet bi dang ket noi (adb)"; Run = { Invoke-Ps "QuanLyAPK.ps1" @("-Action", "Devices") }
           Help = "Liet ke may ao / dien thoai ma adb thay. Dien thoai that: bat 'Go loi USB' trong Tuy chon nha phat trien." },
        @{ Ten = "Keo code moi nhat tu GitHub (git pull)"; Run = { Invoke-GitPull }
           Help = "Lay code moi cua nhanh dang dung. Neu dang co file sua chua commit thi KHONG keo (de khong mat thay doi).`nSau do: code server doi -> Quan ly server -> Cap nhat code; code game doi -> build lai APK." },
        @{ Ten = "Tao anh HD va build client J2ME (TaoAnhHD.bat)"; Run = { Invoke-Bat "TaoAnhHD.bat" }; NoWait = $true
           Help = "Phong to anh goc x3 vao client_hd roi build lai client\LongTinh.jar co kem anh HD (lau). Anh ve tay dat san trong client_hd`n(moi hon anh goc) khong bi ghi de." },
        @{ Ten = "Mo client HD tren may tinh"; Run = { Open-HdClient }
           Help = "Choi thu tren PC bang client HD (hdclient\LongTinhHD.bat). F11: toan man hinh, F12: chup anh. Can build hdclient truoc." },
        @{ Ten = "Xem truoc giao dien client (xuat anh PNG)"; Run = { Invoke-Bat "source\XemTruocGiaoDien.bat" }; NoWait = $true
           Help = "Bien dich client_src va xuat anh cac man hinh (HUD, tui do, cua hang, nhiem vu...) vao source\xem_truoc, khong can server." },
        @{ Ten = "Mo thu muc APK"; Run = { Open-Folder "mobile\apk" }
           Help = "Mo mobile\apk trong Explorer de chep APK sang dien thoai / gui cho nguoi khac." }
    )
}

$MenuHeThong = @{
    Kind = "HeThong"
    Title = "QUAN LY HE THONG"
    Intro = "Database MySQL, file cau hinh bi mat / token, sao luu, doi IP client, don rac, kiem tra phan mem can co."
    Items = @(
        @{ Ten = "Kiem tra moi truong (Java, MySQL, Android, Python, Git, IP)"; Run = { Show-Environment }
           Help = "Xem may da cai du phan mem chua, server dang chay hay dung, o dia con trong bao nhieu va IP may nay.`nNen chay dau tien tren may moi." },
        @{ Ten = "Cai dat / cap nhat database (CaiDat_Database.bat)"; Run = { Invoke-Ps "CaiDat.ps1" @("-NoPause") }
           Help = "Tu tim mysql.exe, hoi dia chi / cong / tai khoan / mat khau MySQL, tao 3 database xj_account, xj_gameserver_9, xj_resource`nva ghi cau hinh server. Chay lai: Enter = GIU du lieu (chi cap nhat cau hinh), 'y' = XOA va tao lai tu dau.`nCung dung de tao lai server\conf\server.xml, service\gm.xml, service\share.xml neu bi thieu." },
        @{ Ten = "Kiem tra file cau hinh bi mat"; Run = { Show-SecretStatus }
           Help = "Xem cac file chua mat khau DB / token (khong co tren git) da co du chua va can chay gi neu thieu." },
        @{ Ten = "Tao / kiem tra token quan tri"; Run = { Invoke-InitToken }
           Help = "Tao server\conf\gateway.local.properties neu chua co va sinh token quan tri ngau nhien (>= 32 ky tu) neu token`nhien tai yeu / trong. Token cu du manh thi giu nguyen. May chu dang nhap KHONG chay neu token ngan hon 32 ky tu." },
        @{ Ten = "Sao luu du lieu (MySQL -> file .sql)"; Run = { Invoke-Ps "SaoLuuDuLieu.ps1" }
           Help = "Dung mysqldump xuat 3 database ra file sao luu. PHAI dung server truoc (Quan ly server -> 2).`nNen sao luu truoc khi cai lai database, cap nhat code lon hoac nap nhan vat. (= SaoLuuDuLieu.bat)" },
        @{ Ten = "Doi IP may chu trong client J2ME (DoiIP_Client.bat)"; Run = { Invoke-Ps "DoiIP.ps1" }; NoWait = $true
           Help = "Tao ban client\LongTinh_<IP>.jar tro toi IP may chu khac, de choi tren may khac trong mang LAN.`n(APK dung muc 'Build APK tro toi IP may chu khac' o Quan ly phien ban.)" },
        @{ Ten = "Don rac (gom file cu vao _rac, khong xoa)"; Run = { Invoke-Bat "DonRac.bat" }; NoWait = $true
           Help = "Chuyen cac file build cu / thua vao thu muc _rac kem danh sach ly do (_rac\DANH_SACH.txt). KHONG xoa gi.`nChay game/server thu, neu on thi tu xoa thu muc _rac. (= DonRac.bat)" },
        @{ Ten = "Mo thu muc log server"; Run = { Open-Folder "server\log" }
           Help = "Mo server\log trong Explorer (console.log, console.prev.log)." },
        @{ Ten = "Mo thu muc goc game"; Run = { Open-Folder "." }
           Help = "Mo thu muc chua game trong Explorer." },
        @{ Ten = "Doc HUONG_DAN.txt day du (Notepad)"; Run = { Start-Process notepad.exe (Join-Path $Root "HUONG_DAN.txt") | Out-Null }
           Help = "Tai lieu day du: cai dat, cong mang, nap diem, bot, xu ly loi." }
    )
}

$Groups = [ordered]@{ "1" = $MenuServer; "2" = $MenuPhienBan; "3" = $MenuHeThong }

# ------------------------------------------------------------------ huong dan

function Show-GroupHelp($menu) {
    Clear-Host
    Say "================ HUONG DAN: $($menu.Title) ================" Cyan
    Say $menu.Intro
    $i = 1
    foreach ($it in $menu.Items) {
        Say ""
        Say ("{0,2}. {1}" -f $i, $it.Ten) Yellow
        foreach ($line in ($it.Help -split "`n")) { Say "    $line" }
        $i++
    }
}

function Show-ItemHelp($menu, [int]$n) {
    if ($n -lt 1 -or $n -gt $menu.Items.Count) { Say "Khong co muc $n." Yellow; return }
    $it = $menu.Items[$n - 1]
    Say ""
    Say ("Huong dan muc {0}: {1}" -f $n, $it.Ten) Yellow
    foreach ($line in ($it.Help -split "`n")) { Say "  $line" }
}

function Show-QuickStart {
    Clear-Host
    Say "================ CAI DAT LAN DAU / MAY MOI ================" Cyan
    Say "1. Cai Java (Eclipse Temurin 17/21 hoac JDK 21+) va MySQL (5.7/8.x/9.x, XAMPP/Laragon cung duoc)."
    Say "2. Quan ly he thong -> Kiem tra moi truong: xem con thieu gi."
    Say "3. Quan ly he thong -> Cai dat / cap nhat database (nhap mat khau MySQL; lan dau chon tao moi)."
    Say "4. Quan ly he thong -> Tao / kiem tra token quan tri (khoi dong server cung tu lam buoc nay)."
    Say "5. Quan ly server -> Khoi dong server. Doi toi khi bao 3 cong 6751/7000/999 da mo."
    Say "6. Quan ly server -> Kiem tra server bang client gia lap: thay dang nhap + vao game la OK."
    Say "7. (Choi tren Android) Cai Android Studio + tao may ao, roi Quan ly phien ban -> Cap nhat APK."
    Say ""
    Say "================ VIEC HANG NGAY ================" Cyan
    Say "- Bat server      : Quan ly server -> 1.   Tat truoc khi tat may: Quan ly server -> 2 (luu nhan vat)."
    Say "- Co code moi     : Quan ly phien ban -> Keo code moi; roi Quan ly server -> Cap nhat code (code server)"
    Say "                    va/hoac Quan ly phien ban -> Cap nhat APK (code game)."
    Say "- Ra ban APK moi  : Quan ly phien ban -> Cap nhat APK (tu tang 0.1) hoac Build voi so phien ban tu chon."
    Say "- Truoc viec lon  : dung server -> Quan ly he thong -> Sao luu du lieu."
}

function Show-Troubleshoot {
    Clear-Host
    Say "================ LOI HAY GAP ================" Cyan
    Say "- 'Thieu file cau hinh server\conf\server.xml...' : Quan ly he thong -> Cai dat database, chon Enter (giu du lieu)."
    Say "- May chu dang nhap (7000/999) khong chay          : token ngan hon 32 ky tu -> Quan ly he thong -> Tao / kiem tra token."
    Say "- 'Server dang chay roi'                            : da mo bang cach khac; xem Quan ly server -> Trang thai, hoac Dung."
    Say "- Cong 7000 / 999 bi chiem                          : doi http_port / charge_port trong server\conf\gateway.properties."
    Say "- Cap nhat code bao loi bien dich                   : server van chay ban cu, khong mat gi; sua loi roi chay lai."
    Say "- Build APK loi la                                  : Quan ly phien ban -> Build APK sach tu dau."
    Say "- Khong thay may ao / dien thoai                    : Quan ly phien ban -> Xem thiet bi; bat may ao hoac cam lai cap USB."
    Say "- Sao luu / nap nhan vat bao 'server van dang chay' : Quan ly server -> Dung server an toan, doi tat han roi lam lai."
    Say "- Chi tiet hon: Quan ly he thong -> Doc HUONG_DAN.txt (phan XU LY LOI)."
}

function Show-HelpMenu {
    while ($true) {
        Clear-Host
        Say "======================= HUONG DAN =======================" Cyan
        Say " 1. Gioi thieu cac chuong trinh quan ly"
        Say " 2. Huong dan QUAN LY SERVER (tung chuc nang)"
        Say " 3. Huong dan QUAN LY PHIEN BAN & BUILD (tung chuc nang)"
        Say " 4. Huong dan QUAN LY HE THONG (tung chuc nang)"
        Say " 5. Cai dat lan dau / viec hang ngay"
        Say " 6. Loi hay gap va cach xu ly"
        Say " 7. Doc HUONG_DAN.txt day du (Notepad)"
        Say " 0. Quay lai"
        Say "=========================================================" Cyan
        $c = Read-Host "Chon"
        switch ($c) {
            "0" { return }
            "1" {
                Clear-Host
                Say "================ GIOI THIEU ================" Cyan
                Say "QuanLyGame.bat gom moi cong cu quan ly game vao 3 chuong trinh:"
                foreach ($k in $Groups.Keys) { Say ""; Say "$k. $($Groups[$k].Title)" Yellow; Say "   $($Groups[$k].Intro)" }
                Say ""
                Say "Trong moi menu:  go so de chay chuc nang,  'h' = huong dan ca nhom,  'h' + so (vd h3) = huong dan mot muc,  0 = quay lai."
                Say "Cac file .bat cu (ChayServer.bat, QuanLyServer.bat, CapNhatAPK.bat, MayAo.bat, CaiDat_Database.bat...) van dung duoc nhu truoc;"
                Say "QuanLyGame chi goi lai chung, khong thay doi cach chung lam viec."
                Wait-Enter
            }
            "2" { Show-GroupHelp $MenuServer; Wait-Enter }
            "3" { Show-GroupHelp $MenuPhienBan; Wait-Enter }
            "4" { Show-GroupHelp $MenuHeThong; Wait-Enter }
            "5" { Show-QuickStart; Wait-Enter }
            "6" { Show-Troubleshoot; Wait-Enter }
            "7" { Start-Process notepad.exe (Join-Path $Root "HUONG_DAN.txt") | Out-Null }
            default { Say "Chon 0-7." Yellow; Start-Sleep -Milliseconds 800 }
        }
    }
}

# ------------------------------------------------------------------ vong lap menu

function Show-SubMenu($menu) {
    while ($true) {
        Clear-Host
        Say "================ $($menu.Title) ================" Cyan
        Say $menu.Intro DarkGray
        if ($menu.Kind -eq "Server") {
            $running = Test-ServerRunning
            Say ("Trang thai: " + $(if ($running) { "DANG CHAY" } else { "dang dung" })) $(if ($running) { "Green" } else { "Yellow" })
        } elseif ($menu.Kind -eq "PhienBan") {
            Say "Phien ban APK hien tai: $((Read-ApkVersion).Name)" Green
        }
        $i = 1
        foreach ($it in $menu.Items) { Say ("{0,3}. {1}" -f $i, $it.Ten); $i++ }
        Say "  h. Huong dan nhom nay   (h + so, vd h2: huong dan mot muc)"
        Say "  0. Quay lai menu chinh"
        $c = (Read-Host "Chon").Trim().ToLower()
        if ($c -eq "") { continue }
        if ($c -eq "0") { return }
        if ($c -eq "h") { Show-GroupHelp $menu; Wait-Enter; continue }
        if ($c -match '^h\s*(\d+)$') { Show-ItemHelp $menu ([int]$Matches[1]); Wait-Enter; continue }
        $n = 0
        if (-not [int]::TryParse($c, [ref]$n) -or $n -lt 1 -or $n -gt $menu.Items.Count) {
            Say "Lua chon khong hop le (0-$($menu.Items.Count) hoac h)." Yellow; Start-Sleep -Milliseconds 900; continue
        }
        $it = $menu.Items[$n - 1]
        Clear-Host
        Say ">>> $($it.Ten)" Cyan
        Say ""
        try { & $it.Run } catch { Say "LOI: $($_.Exception.Message)" Red }
        if (-not $it.NoWait) { Wait-Enter }
    }
}

function Show-MainMenu {
    while ($true) {
        Clear-Host
        $running = Test-ServerRunning
        Say "==========================================================" Cyan
        Say "           TRUNG TAM QUAN LY GAME LONG TINH" Cyan
        Say "==========================================================" Cyan
        Say ("Server: " + $(if ($running) { "DANG CHAY" } else { "dang dung" }) + "    |    APK: ban $((Read-ApkVersion).Name)") $(if ($running) { "Green" } else { "Yellow" })
        Say ""
        Say " 1. Quan ly SERVER        (bat/tat, trang thai, log, cap nhat code server)"
        Say " 2. Quan ly PHIEN BAN     (so phien ban, build APK, may ao, keo code moi)"
        Say " 3. Quan ly HE THONG      (database, token, sao luu, doi IP, don rac, kiem tra)"
        Say " 4. HUONG DAN             (giai thich tung chuc nang, cai dat lan dau, loi hay gap)"
        Say " 0. Thoat"
        Say "==========================================================" Cyan
        $c = (Read-Host "Chon").Trim()
        switch ($c) {
            "0" { return }
            "4" { Show-HelpMenu }
            default {
                if ($Groups.Contains($c)) { Show-SubMenu $Groups[$c] }
                elseif ($c) { Say "Chon 0-4." Yellow; Start-Sleep -Milliseconds 800 }
            }
        }
    }
}

switch ($Nhom) {
    "Server"   { Show-SubMenu $MenuServer }
    "PhienBan" { Show-SubMenu $MenuPhienBan }
    "HeThong"  { Show-SubMenu $MenuHeThong }
    "HuongDan" { Show-HelpMenu }
    default    { Show-MainMenu }
}
exit 0
