$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$serverProcess = Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'" |
    Where-Object { $_.CommandLine -match 'hero\.entrance\.R_HeroStart' }

if ($serverProcess) {
    throw 'Game server van dang chay. Hay dung server truoc (QuanLyServer.bat -> 2, hoac Ctrl+C trong cua so ChayServer.bat), doi den khi server dung han roi chay lai.'
}

$dumpCommand = Get-Command mysqldump.exe -ErrorAction SilentlyContinue
$dumpExecutable = if ($dumpCommand) { $dumpCommand.Source } else { $null }
if (-not $dumpExecutable) {
    $candidates = @(
        "$env:ProgramFiles\MySQL\MySQL Server 9.0\bin\mysqldump.exe",
        "$env:ProgramFiles\MySQL\MySQL Server 8.4\bin\mysqldump.exe",
        "$env:ProgramFiles\MySQL\MySQL Server 8.0\bin\mysqldump.exe",
        "$env:ProgramFiles\MySQL\MySQL Server 5.7\bin\mysqldump.exe",
        'C:\xampp\mysql\bin\mysqldump.exe'
    )
    $dumpPath = $candidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
    if ($dumpPath) { $dumpExecutable = $dumpPath }
}

if (-not $dumpExecutable) {
    throw 'Khong tim thay mysqldump.exe. Hay them thu muc MySQL\bin vao PATH hoac cai MySQL Command Line Client.'
}

$username = Read-Host 'Tai khoan MySQL (Enter de dung root)'
if ([string]::IsNullOrWhiteSpace($username)) {
    $username = 'root'
}
$hostName = Read-Host 'MySQL host (Enter de dung 127.0.0.1)'
if ([string]::IsNullOrWhiteSpace($hostName)) {
    $hostName = '127.0.0.1'
}
$portText = Read-Host 'MySQL port (Enter de dung 3306)'
if ([string]::IsNullOrWhiteSpace($portText)) {
    $portText = '3306'
}
$port = 0
if (-not [int]::TryParse($portText, [ref]$port) -or $port -lt 1 -or $port -gt 65535) {
    throw 'Cong MySQL khong hop le.'
}

$backupDirectory = Join-Path $root 'backups'
New-Item -ItemType Directory -Path $backupDirectory -Force | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd_HHmmss'
$backupFile = Join-Path $backupDirectory "LongTinh_$stamp.sql"
$partialFile = "$backupFile.partial"

Write-Host 'Nhap mat khau MySQL khi mysqldump hoi. Mat khau khong duoc luu vao script.'
$arguments = @(
    "--host=$hostName",
    "--port=$port",
    "--user=$username",
    '--password',
    '--single-transaction',
    '--routines',
    '--events',
    '--databases',
    'xj_account',
    'xj_gameserver_9',
    "--result-file=$partialFile"
)

& $dumpExecutable @arguments
if ($LASTEXITCODE -ne 0) {
    throw "mysqldump ket thuc voi ma loi $LASTEXITCODE. Ban dang tao do dang o: $partialFile"
}

if (-not (Test-Path -LiteralPath $partialFile) -or (Get-Item -LiteralPath $partialFile).Length -eq 0) {
    throw "Khong tao duoc file backup hop le: $partialFile"
}

Move-Item -LiteralPath $partialFile -Destination $backupFile
Write-Host "Da sao luu xong: $backupFile"
