# Long Tinh - cai dat database va cau hinh ket noi MySQL
# Chay bang: CaiDat_Database.bat (hoac: powershell -ExecutionPolicy Bypass -File tools\CaiDat.ps1)
# Chay tu dong khong hoi: tools\CaiDat.ps1 -DbHost 127.0.0.1 -DbPort 3306 -DbUser root -DbPass <mat_khau> -Mode keep|reset -NoPause
param([string]$DbHost, [string]$DbPort, [string]$DbUser, [string]$DbPass, [string]$Mode, [switch]$NoPause)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$server = Join-Path $root 'server'
$db = Join-Path $root 'db'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

function Say($m, $c = 'Gray') { Write-Host $m -ForegroundColor $c }

# ---------------------------------------------------------------- tim mysql.exe
$mysql = $null
$cmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
if ($cmd) { $mysql = $cmd.Source }
if (-not $mysql) {
    $cands = @()
    foreach ($base in @("$env:ProgramFiles\MySQL", "${env:ProgramFiles(x86)}\MySQL", "C:\xampp\mysql\bin", "C:\laragon\bin\mysql", "C:\wamp64\bin\mysql", "C:\MySQL")) {
        if (Test-Path $base) { $cands += Get-ChildItem -Path $base -Recurse -Filter mysql.exe -ErrorAction SilentlyContinue }
    }
    $svc = Get-CimInstance Win32_Service -ErrorAction SilentlyContinue | Where-Object { $_.PathName -match 'mysqld' }
    foreach ($s in $svc) {
        $p = ($s.PathName -replace '^"([^"]+)".*$', '$1') -replace 'mysqld(\.exe)?$', 'mysql.exe'
        if (Test-Path $p) { $cands += Get-Item $p }
    }
    if ($cands.Count -gt 0) { $mysql = ($cands | Sort-Object @{e={ if ($_.FullName -match 'Server') { 0 } else { 1 } }}, @{e={$_.FullName}; Descending=$true} | Select-Object -First 1).FullName }
}
if (-not $mysql) {
    Say "Khong tim thay mysql.exe. Hay nhap duong dan (vd C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe):" Yellow
    $mysql = Read-Host 'mysql.exe'
}
if (-not (Test-Path $mysql)) { Say "Khong co file $mysql" Red; exit 1 }
Say "Dung MySQL client: $mysql" Cyan

$svcs = Get-Service -ErrorAction SilentlyContinue | Where-Object { $_.Name -match 'mysql' -or $_.DisplayName -match 'mysql' }
foreach ($s in $svcs) { Say ("Dich vu MySQL: {0} ({1})" -f $s.Name, $s.Status) }

# ---------------------------------------------------------------- thong tin ket noi
$auto = $PSBoundParameters.ContainsKey('DbPass')
$hostName = $DbHost; if (-not $hostName -and -not $auto) { $hostName = Read-Host 'Dia chi MySQL [127.0.0.1]' }; if (-not $hostName) { $hostName = '127.0.0.1' }
$port = $DbPort; if (-not $port -and -not $auto) { $port = Read-Host 'Cong MySQL [3306]' }; if (-not $port) { $port = '3306' }
$user = $DbUser; if (-not $user -and -not $auto) { $user = Read-Host 'Tai khoan MySQL [root]' }; if (-not $user) { $user = 'root' }
if ($auto) { $pass = $DbPass } else {
    $sec = Read-Host "Mat khau cua $user" -AsSecureString
    $pass = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec))
}
function Wait-End($msg) { if (-not $NoPause) { Read-Host $msg | Out-Null } }

$cnf = Join-Path $env:TEMP ('longtinh_' + [guid]::NewGuid().ToString('N') + '.cnf')
$pq = $pass.Replace('\', '\\').Replace('"', '\"')
Set-Content -Path $cnf -Encoding ASCII -Value "[client]`r`nuser=$user`r`npassword=""$pq""`r`nhost=$hostName`r`nport=$port`r`ndefault-character-set=utf8"

function Mysql([string]$argLine, [string]$inputFile) {
    $out = Join-Path $env:TEMP ('lt_out_' + [guid]::NewGuid().ToString('N') + '.txt')
    $err = Join-Path $env:TEMP ('lt_err_' + [guid]::NewGuid().ToString('N') + '.txt')
    $all = ('--defaults-extra-file="{0}" ' -f $cnf) + $argLine
    $sp = @{ FilePath = $mysql; ArgumentList = $all; RedirectStandardOutput = $out; RedirectStandardError = $err; Wait = $true; NoNewWindow = $true; PassThru = $true }
    if ($inputFile) { $sp.RedirectStandardInput = $inputFile }
    $p = Start-Process @sp
    $o = (Get-Content $out -Raw -ErrorAction SilentlyContinue)
    $e = (Get-Content $err -Raw -ErrorAction SilentlyContinue)
    Remove-Item $out, $err -ErrorAction SilentlyContinue
    if ($p.ExitCode -ne 0) { throw ("MySQL bao loi:`n" + $e) }
    if ($o) { return $o.Trim() } else { return '' }
}

function RunSql([string]$database, [string]$file) {
    $a = '--init-command="SET SESSION sql_mode=''NO_ENGINE_SUBSTITUTION''"'
    if ($database) { $a += ' ' + $database }
    try { Mysql $a $file | Out-Null }
    catch { throw ("Loi khi chay {0}: {1}" -f (Split-Path -Leaf $file), $_.Exception.Message) }
}

try {
    try { $ver = Mysql '-N -e "SELECT VERSION()"' $null }
    catch { throw ("Khong ket noi duoc MySQL (kiem tra dich vu MySQL da chay, dung cong va mat khau).`n" + $_.Exception.Message) }
    Say "Ket noi MySQL thanh cong, phien ban: $ver" Green

    $exists = Mysql '-N -e "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME=''xj_gameserver_9''"' $null
    if ("$exists".Trim() -eq '1') {
        if ($Mode -eq 'reset') { $ans = 'y' } elseif ($Mode -eq 'keep') { $ans = '' }
        else { $ans = Read-Host 'Database Long Tinh da ton tai. Xoa va tao lai tu dau? (y = co, Enter = giu nguyen du lieu)' }
        if ($ans -ne 'y') { Say 'Giu nguyen database, chi cap nhat cau hinh.' Yellow; $skipDb = $true }
    }
    if (-not $skipDb) {
        Say '[1/6] Tao database...'
        RunSql '' (Join-Path $db '00_tao_database.sql')
        Say '[2/6] xj_account...'
        RunSql '' (Join-Path $db '01_xj_account.sql')
        Say '[3/6] xj_gameserver_9...'
        RunSql 'xj_gameserver_9' (Join-Path $db '02_xj_gameserver_9.sql')
        Say '[4/6] xj_resource...'
        RunSql 'xj_resource' (Join-Path $db '03_xj_resource.sql')
        Say '[5/6] Bang lich su hoat dong + bot...'
        RunSql '' (Join-Path $db '20_lich_su_hoat_dong.sql')
        Say '[6/6] Nhan vat Rubi (tai khoan rubi / rubi123)...'
        RunSql '' (Join-Path $db '10_rubi.sql')
        $extra = Join-Path $db '11_rubi_lucsi_saihau.sql'
        if (Test-Path $extra) { Say '      + RubiLucSi, RubiSaiHau...'; RunSql '' $extra }
        $three = Join-Path $db '16_rubi_3_nhan_vat_max.sql'
        if (Test-Path $three) { Say '      + 3 nhan vat Rubi dung phai (Luc Si / Phu Thuy / Sai Hau)...'; RunSql '' $three }
        Say 'Da nap xong database.' Green
    }
} catch {
    Say $_.Exception.Message Red
    Remove-Item $cnf -ErrorAction SilentlyContinue
    Wait-End 'Nhan Enter de thoat'
    exit 1
} finally {
    Remove-Item $cnf -ErrorAction SilentlyContinue
}

# ---------------------------------------------------------------- ghi cau hinh
# File cau hinh chua mat khau khong co tren git: tao tu ban mau *.example neu chua co.
. (Join-Path $PSScriptRoot 'CauHinhBiMat.ps1')
foreach ($f in (Initialize-SecretConfigFiles $server)) { Say "Tao $f tu ban mau .example" }
function XmlEsc([string]$s) { return [Security.SecurityElement]::Escape($s) }
function Patch([string]$file, [scriptblock]$fn) {
    $p = Join-Path $server $file
    $bytes = [IO.File]::ReadAllBytes($p)
    $bom = ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF)
    $text = [Text.Encoding]::UTF8.GetString($bytes)
    if ($bom) { $text = $text.Substring(1) }
    $text = & $fn $text
    $enc = New-Object Text.UTF8Encoding($bom)
    [IO.File]::WriteAllText($p, $text, $enc)
}
$hp = "$hostName`:$port"
$xp = XmlEsc $pass
$xu = XmlEsc $user
Patch 'conf\server.xml' {
    param($t)
    $t = [regex]::Replace($t, 'jdbc:mysql://[^/]+/', { param($m) "jdbc:mysql://$hp/" })
    $t = [regex]::Replace($t, '<user_name>[^<]*</user_name>', { param($m) "<user_name>$xu</user_name>" })
    $t = [regex]::Replace($t, '<password>[^<]*</password>', { param($m) "<password>$xp</password>" })
    return $t
}
Patch 'service\share.xml' {
    param($t)
    $t = [regex]::Replace($t, '<resource_DB_url>[^<]*</resource_DB_url>', { param($m) "<resource_DB_url>$hp</resource_DB_url>" })
    $t = [regex]::Replace($t, '<resource_DB_username>[^<]*</resource_DB_username>', { param($m) "<resource_DB_username>$xu</resource_DB_username>" })
    $t = [regex]::Replace($t, '<resource_DB_password>[^<]*</resource_DB_password>', { param($m) "<resource_DB_password>$xp</resource_DB_password>" })
    return $t
}
Patch 'service\gm.xml' {
    param($t)
    $t = [regex]::Replace($t, '<gm_db_url>[^<]*</gm_db_url>', { param($m) "<gm_db_url>$hp</gm_db_url>" })
    $t = [regex]::Replace($t, '<gm_name>[^<]*</gm_name>', { param($m) "<gm_name>$xu</gm_name>" })
    $t = [regex]::Replace($t, '<gm_password>[^<]*</gm_password>', { param($m) "<gm_password>$xp</gm_password>" })
    return $t
}
# Mat khau + token chi ghi vao gateway.local.properties (khong dua len git); file nay ghi de gateway.properties.
$localCfg = Join-Path $server 'conf\gateway.local.properties'
Set-PropertyValue $localCfg 'db_host' $hp
Set-PropertyValue $localCfg 'db_user' $user.Replace('\', '\\')
Set-PropertyValue $localCfg 'db_password' $pass.Replace('\', '\\')
$tok = Initialize-AdminToken $server
if ($tok.Source -eq 'generated') {
    Say 'Da tao token quan tri ngau nhien trong server\conf\gateway.local.properties (dung de dang nhap trang quan tri).' Yellow
}
Say "Da ghi dia chi $hp va mat khau vao cau hinh server." Green
Say 'Buoc tiep theo: chay ChayServer.bat' Cyan
Wait-End 'Nhan Enter de dong'

