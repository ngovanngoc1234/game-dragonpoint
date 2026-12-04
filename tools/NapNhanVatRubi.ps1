$ErrorActionPreference = 'Stop'
# Nap lai 3 nhan vat cua tai khoan rubi (db\16_rubi_3_nhan_vat_max.sql). Phai dung game server truoc.
$root = Split-Path -Parent $PSScriptRoot
$sqlFile = Join-Path $root 'db\16_rubi_3_nhan_vat_max.sql'
if (-not (Test-Path -LiteralPath $sqlFile)) { throw "Khong thay $sqlFile" }

$serverProcess = Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'" |
    Where-Object { $_.CommandLine -match 'hero\.entrance\.R_HeroStart' }
if ($serverProcess) {
    throw 'Game server van dang chay. Hay dung server truoc (QuanLyServer.bat -> 2, hoac Ctrl+C trong cua so ChayServer.bat), doi den khi dung han roi chay lai.'
}

$cmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
$mysql = if ($cmd) { $cmd.Source } else { $null }
if (-not $mysql) {
    $cands = @()
    foreach ($base in @("$env:ProgramFiles\MySQL", "${env:ProgramFiles(x86)}\MySQL", 'C:\xampp\mysql\bin', 'C:\laragon\bin\mysql', 'C:\wamp64\bin\mysql', 'C:\MySQL')) {
        if (Test-Path $base) { $cands += Get-ChildItem -Path $base -Recurse -Filter mysql.exe -ErrorAction SilentlyContinue }
    }
    if ($cands.Count -gt 0) { $mysql = ($cands | Sort-Object FullName -Descending | Select-Object -First 1).FullName }
}
if (-not $mysql) { $mysql = Read-Host 'Khong tim thay mysql.exe. Nhap duong dan day du' }
if (-not (Test-Path -LiteralPath $mysql)) { throw "Khong co file $mysql" }

$user = Read-Host 'Tai khoan MySQL (Enter = root)'; if ([string]::IsNullOrWhiteSpace($user)) { $user = 'root' }
$dbHost = Read-Host 'MySQL host (Enter = 127.0.0.1)'; if ([string]::IsNullOrWhiteSpace($dbHost)) { $dbHost = '127.0.0.1' }
$port = Read-Host 'MySQL port (Enter = 3306)'; if ([string]::IsNullOrWhiteSpace($port)) { $port = '3306' }
$secure = Read-Host 'Mat khau MySQL' -AsSecureString
$plain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))

Write-Host 'Dang tao lai 3 nhan vat: RubiLucSi (Luc Si Tu La), RubiPhuThuy (Phu Thuy Dieu Thu), RubiSaiHau (Sai Hau Than Tien) ...' -ForegroundColor Cyan
$env:MYSQL_PWD = $plain
try {
    $info = New-Object System.Diagnostics.ProcessStartInfo
    $info.FileName = $mysql
    $info.Arguments = "--host=$dbHost --port=$port --user=$user --default-character-set=utf8mb4 --table"
    $info.RedirectStandardInput = $true
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $info.UseShellExecute = $false
    $p = [System.Diagnostics.Process]::Start($info)
    $sql = [IO.File]::ReadAllText($sqlFile, (New-Object Text.UTF8Encoding($false)))
    $p.StandardInput.Write($sql)
    $p.StandardInput.Close()
    $out = $p.StandardOutput.ReadToEnd()
    $err = $p.StandardError.ReadToEnd()
    $p.WaitForExit()
    if ($out) { Write-Host $out }
    if ($p.ExitCode -ne 0) { throw ("mysql loi: " + $err) }
    Write-Host 'Xong. Dang nhap bang tai khoan rubi / mat khau rubi123 - se thay 3 nhan vat.' -ForegroundColor Green
} finally {
    Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
}
