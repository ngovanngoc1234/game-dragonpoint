[CmdletBinding()]
param(
    [ValidateSet("Menu", "Start", "Stop", "Restart", "Update", "Status", "Log")]
    [string]$Action = "Menu",
    # Chi dinh token quan tri moi (ghi vao server\conf\gateway.properties khi cap nhat)
    [string]$AdminToken = "",
    # Cap nhat module nao: all = compat + ext + login
    [ValidateSet("all", "login", "ext", "compat")]
    [string]$Module = "all"
)

# Quan ly server Long Tinh: khoi dong / dung an toan / cap nhat code / trang thai / log.
# Luong cap nhat: bien dich TAT CA module vao thu muc tam -> (loi thi dung lai, server khong bi dong toi)
#   -> dung server an toan (luu nhan vat) -> sao luu jar cu vao server\lib_backup -> thay jar moi
#   -> khoi dong -> neu khong len thi tu khoi phuc jar cu va khoi dong lai.
# File nay chi dung ky tu ASCII de Windows PowerShell 5.1 doc dung (file khong co BOM).

$ErrorActionPreference = "Stop"
try { [Console]::OutputEncoding = [Text.Encoding]::UTF8 } catch { }

$root = Split-Path -Parent $PSScriptRoot
$serverRoot = Join-Path $root "server"
$libRoot = Join-Path $serverRoot "lib"
$libBackupRoot = Join-Path $serverRoot "lib_backup"
$srcRoot = Join-Path $root "source"
$configPath = Join-Path $serverRoot "conf\gateway.properties"
$logDir = Join-Path $serverRoot "log"
$consoleLog = Join-Path $logDir "console.log"
$consolePrevLog = Join-Path $logDir "console.prev.log"

$gamePort = 6751
$loginPort = 7000
$adminPort = 999
$serverPorts = @(6751, 6752, 7000, 999, 10002)
$readyPorts = @($gamePort, $loginPort, $adminPort)
$startTimeoutSec = 180
$stopTimeoutSec = 90
$keepBackups = 5
$defaultToken = "adminrubi"

# Thu tu build: compat (driver MySQL) -> ext (bot, su kien, khoi dong may chu dang nhap) -> login
$modules = [ordered]@{
    compat = @{ Src = "compat_src"; Jar = "longtinh-compat.jar" }
    ext    = @{ Src = "server_ext_src"; Jar = "longtinh-ext.jar" }
    login  = @{ Src = "login_src"; Jar = "longtinh-login.jar" }
}

# ------------------------------------------------------------------ tien ich

function Quote-Arg([string]$value) {
    # javac/jar: dau "\" o cuoi truoc dau nhay se bi hieu la ky tu thoat -> doi sang "/" (Windows van hieu)
    return '"' + $value.Replace('\', '/') + '"'
}

function Invoke-NativeTool {
    param(
        [Parameter(Mandatory)][string]$Executable,
        [Parameter(Mandatory)][string]$ArgumentText,
        [string]$WorkingDirectory = $root,
        [switch]$Quiet
    )
    $p = @{
        FilePath = $Executable
        ArgumentList = $ArgumentText
        WorkingDirectory = $WorkingDirectory
        Wait = $true
        PassThru = $true
        NoNewWindow = $true
    }
    if ($Quiet) {
        $p.RedirectStandardOutput = [IO.Path]::GetTempFileName()
        $p.RedirectStandardError = [IO.Path]::GetTempFileName()
    }
    try {
        $process = Start-Process @p
        return $process.ExitCode
    } finally {
        if ($Quiet) { Remove-Item $p.RedirectStandardOutput, $p.RedirectStandardError -ErrorAction SilentlyContinue }
    }
}

function Find-Jdk {
    $candidates = New-Object System.Collections.Generic.List[string]
    $cmd = Get-Command javac -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cmd) { $candidates.Add($cmd.Source) }
    if ($env:JAVA_HOME) { $candidates.Add((Join-Path $env:JAVA_HOME "bin\javac.exe")) }
    foreach ($base in @("$env:ProgramFiles\Java", "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Zulu")) {
        if (Test-Path $base) {
            Get-ChildItem $base -Recurse -Filter javac.exe -ErrorAction SilentlyContinue |
                Sort-Object FullName -Descending | ForEach-Object { $candidates.Add($_.FullName) }
        }
    }
    foreach ($javac in $candidates) {
        if (-not $javac -or -not (Test-Path $javac -PathType Leaf)) { continue }
        # javac/jar/java phai cung mot bo JDK (javapath cua Oracle chi co javac, khong co jar)
        $bin = Split-Path -Parent $javac
        $jar = Join-Path $bin "jar.exe"
        $java = Join-Path $bin "java.exe"
        if ((Test-Path $jar) -and (Test-Path $java)) {
            return @{ Javac = $javac; Jar = $jar; Java = $java; Bin = $bin }
        }
    }
    throw "Khong tim thay JDK day du (javac + jar). Hay cai JDK (vd Eclipse Temurin 17/21) va them thu muc bin vao PATH."
}

function Find-RunJava {
    $cmd = Get-Command java -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cmd) { return $cmd.Source }
    try { return (Find-Jdk).Java } catch { }
    throw "Khong tim thay java. Hay cai Java 8 tro len va them vao PATH."
}

function Read-Config {
    if (-not (Test-Path $configPath)) { return "" }
    return [IO.File]::ReadAllText($configPath, [Text.Encoding]::UTF8)
}

function Get-AdminToken {
    $m = [regex]::Match((Read-Config), '(?m)^topup_admin_token=([^\r\n]*)')
    if ($m.Success -and $m.Groups[1].Value.Trim()) { return $m.Groups[1].Value.Trim() }
    return $defaultToken   # giong server: de trong thi dung token mac dinh
}

function Update-AdminTokenConfig {
    if (-not (Test-Path $configPath)) { throw "Khong tim thay gateway.properties: $configPath" }
    $text = Read-Config
    $nl = if ($text.Contains("`r`n")) { "`r`n" } else { "`n" }
    $hasLine = $text -match '(?m)^topup_admin_token='
    $hasValue = $text -match '(?m)^topup_admin_token=[^\r\n]*\S'
    $value = $null
    if ($AdminToken.Trim()) { $value = $AdminToken.Trim() }
    elseif (-not $hasValue) { $value = $defaultToken }
    if ($null -eq $value) { return }

    if ($hasLine) {
        $text = [regex]::Replace($text, '(?m)^topup_admin_token=[^\r\n]*', { param($m) "topup_admin_token=$value" })
    } else {
        if ($text.Length -gt 0 -and -not $text.EndsWith("`n")) { $text += $nl }
        $text += "topup_admin_token=$value$nl"
    }
    [IO.File]::WriteAllText($configPath, $text, (New-Object Text.UTF8Encoding($false)))
    if ($value -eq $defaultToken) {
        Write-Host "Token quan tri dang la mac dinh '$defaultToken'. Nen doi: QuanLyServer.ps1 -Action Update -AdminToken <token_moi>" -ForegroundColor Yellow
    } else {
        Write-Host "Da ghi token quan tri moi vao gateway.properties."
    }
}

# ------------------------------------------------------------------ tien trinh server

function Get-ServerProcesses {
    # Server mo bang quyen Administrator (ChayServer.bat "Run as administrator") thi CommandLine = null khi
    # QuanLyServer chay quyen thuong -> nhan them tien trinh java dang giu cong cua server.
    $ownerPids = @(Get-NetTCPConnection -State Listen -LocalPort $serverPorts -ErrorAction SilentlyContinue |
        ForEach-Object { [int]$_.OwningProcess } | Sort-Object -Unique)
    return @(Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'" |
        Where-Object { $_.CommandLine -like '*hero.entrance.R_HeroStart*' -or
            ((-not $_.CommandLine) -and ($ownerPids -contains [int]$_.ProcessId)) })
}

function Get-Listeners {
    return @(Get-NetTCPConnection -State Listen -LocalPort $serverPorts -ErrorAction SilentlyContinue)
}

function Wait-ServerExit([int]$seconds) {
    for ($i = 0; $i -lt $seconds; $i++) {
        if ((Get-ServerProcesses).Count -eq 0) { return $true }
        Start-Sleep -Seconds 1
    }
    return ((Get-ServerProcesses).Count -eq 0)
}

function Show-LogTail([int]$lines = 30) {
    if (Test-Path $consoleLog) {
        Write-Host "----- $lines dong cuoi cua $consoleLog -----" -ForegroundColor DarkGray
        Get-Content $consoleLog -Tail $lines -Encoding UTF8 | ForEach-Object { Write-Host $_ }
        Write-Host "----------------------------------------------------------" -ForegroundColor DarkGray
    } else {
        Write-Host "Chua co $consoleLog (server mo bang ChayServer.bat thi xem truc tiep trong cua so do)."
    }
}

function Stop-Server {
    param([switch]$Force)
    $processes = Get-ServerProcesses
    if ($processes.Count -eq 0) {
        Write-Host "Server dang dung."
        return
    }

    if (-not $Force) {
        # Tat an toan: server chay shutdown hook -> luu tat ca nhan vat, ghi het lich su hoat dong
        $errLog = Join-Path $logDir "err.log"
        $errSizeBefore = 0
        if (Test-Path $errLog) { $errSizeBefore = (Get-Item $errLog).Length }
        $accepted = $false
        try {
            $response = Invoke-WebRequest -Uri "http://127.0.0.1:$adminPort/admin/shutdown" -Method Post `
                -Headers @{ "X-Admin-Token" = (Get-AdminToken) } -UseBasicParsing -TimeoutSec 10
            $accepted = ("$($response.Content)" -like "*SHUTDOWN_OK*")
        } catch {
            Write-Host "Khong gui duoc lenh tat an toan: $($_.Exception.Message)" -ForegroundColor Yellow
        }
        if ($accepted) {
            Write-Host "Dang luu nhan vat va tat server (toi da $stopTimeoutSec giay)..."
            $broken = $false
            for ($i = 0; $i -lt $stopTimeoutSec; $i++) {
                if ((Get-ServerProcesses).Count -eq 0) {
                    Write-Host "Server da dung an toan."
                    Start-Sleep -Seconds 1
                    return
                }
                # Lenh tat bi loi ben trong server (vd jar bi thay khi dang chay) -> khong cho het thoi gian
                if ((Test-Path $errLog) -and (Get-Item $errLog).Length -gt $errSizeBefore) {
                    $fs = [IO.File]::Open($errLog, 'Open', 'Read', 'ReadWrite')
                    try {
                        [void]$fs.Seek($errSizeBefore, 'Begin')
                        $newErr = (New-Object IO.StreamReader($fs)).ReadToEnd()
                    } finally { $fs.Dispose() }
                    if ($newErr -match 'NoClassDefFoundError|ClassNotFoundException|AdminShutdown') {
                        Write-Host "Lenh tat an toan bi loi ben trong server (file jar da bi thay khi server dang chay)." -ForegroundColor Yellow
                        $broken = $true
                        break
                    }
                }
                Start-Sleep -Seconds 1
            }
            if (-not $broken) { Write-Host "Server chua tat sau $stopTimeoutSec giay." -ForegroundColor Yellow }
        } else {
            Write-Host "Server khong nhan lenh tat an toan (ban server cu, sai token, hoac chua khoi dong xong)." -ForegroundColor Yellow
        }
        # Khong hoi nua: server tu luu nhan vat moi 15 giay, buoc dung chi mat toi da ~15 giay gan nhat.
        Write-Host "Buoc dung server (server tu luu nhan vat moi 15 giay nen chi mat toi da ~15 giay gan nhat)..." -ForegroundColor Yellow
    }

    foreach ($process in (Get-ServerProcesses)) {
        Stop-Process -Id $process.ProcessId -Force -ErrorAction SilentlyContinue
        Write-Host "Da buoc dung server PID $($process.ProcessId)"
    }
    if (-not (Wait-ServerExit 15)) { throw "Khong dung duoc tien trinh server. Neu server mo bang quyen Administrator, hay chay QuanLyServer.bat bang quyen Administrator (chuot phai > Run as administrator)." }
    Start-Sleep -Seconds 1   # cho Windows nha cong va file jar
}

function Start-Server {
    $running = Get-ServerProcesses
    if ($running.Count -gt 0) {
        Write-Host "Server dang chay (PID $($running[0].ProcessId))."
        return
    }
    $busy = Get-Listeners
    if ($busy.Count -gt 0) {
        $desc = ($busy | ForEach-Object { "$($_.LocalPort) (PID $($_.OwningProcess))" } | Sort-Object -Unique) -join ", "
        throw "Cong cua server dang bi chuong trinh khac chiem: $desc. Dong chuong trinh do roi thu lai."
    }
    if (-not (Test-Path (Join-Path $serverRoot "xjGameServer.jar"))) {
        throw "Khong tim thay $serverRoot\xjGameServer.jar"
    }

    $java = Find-RunJava
    New-Item -ItemType Directory -Force $logDir | Out-Null
    if (Test-Path $consoleLog) { Move-Item $consoleLog $consolePrevLog -Force }

    # Chay qua cmd de ghi toan bo output vao log\console.log (cua so an, khong phu thuoc cua so PowerShell nay)
    $javaCmd = '"{0}" -Xms256m -Xmx1536m -Dfile.encoding=UTF-8 -Djdbc.drivers=longtinh.compat.CompatDriver -cp "lib\longtinh-ext.jar;xjGameServer.jar;lib\*" hero.entrance.R_HeroStart > "{1}" 2>&1' -f $java, $consoleLog
    $previousOptions = $env:JDK_JAVA_OPTIONS
    $env:JDK_JAVA_OPTIONS = "--add-opens=java.base/java.lang=ALL-UNNAMED -Djava.rmi.server.ignoreStubClasses=true"
    try {
        $shell = Start-Process -FilePath $env:ComSpec -ArgumentList ('/s /c "' + $javaCmd + '"') `
            -WorkingDirectory $serverRoot -WindowStyle Hidden -PassThru
    } finally {
        $env:JDK_JAVA_OPTIONS = $previousOptions
    }

    Write-Host "Dang khoi dong server (java: $java)"
    Write-Host "Log: $consoleLog"
    $sw = [Diagnostics.Stopwatch]::StartNew()
    while ($sw.Elapsed.TotalSeconds -lt $startTimeoutSec) {
        Start-Sleep -Seconds 2
        if ($shell.HasExited) {
            Write-Host ""
            Show-LogTail 30
            throw "Server da thoat ngay khi khoi dong (ma $($shell.ExitCode)). Xem log o tren."
        }
        $open = (Get-Listeners).LocalPort
        $missing = @($readyPorts | Where-Object { $open -notcontains $_ })
        if ($missing.Count -eq 0) {
            $pids = (@(Get-ServerProcesses) | ForEach-Object { $_.ProcessId }) -join ", "
            Write-Host ""
            Write-Host ("Server da khoi dong sau {0:N0} giay. PID: {1}" -f $sw.Elapsed.TotalSeconds, $pids)
            Write-Host "Trang quan tri: http://127.0.0.1:$adminPort/admin/login"
            return
        }
        Write-Host -NoNewline "."
    }
    Write-Host ""
    Show-LogTail 30
    throw "Sau $startTimeoutSec giay van chua mo du cong $($readyPorts -join ', '). Server van chay nen (xem Trang thai / log)."
}

function Restart-Server {
    Stop-Server
    if ((Get-ServerProcesses).Count -gt 0) { throw "Server chua dung han." }
    Start-Server
}

function Show-Status {
    $processes = Get-ServerProcesses
    if ($processes.Count -eq 0) {
        Write-Host "Trang thai: DANG DUNG"
    } else {
        Write-Host "Trang thai: DANG CHAY" -ForegroundColor Green
        foreach ($process in $processes) {
            $since = ""
            if ($process.CreationDate) { $since = " tu " + $process.CreationDate.ToString("dd/MM HH:mm:ss") }
            Write-Host ("  PID {0}{1}, RAM {2:N0} MB" -f $process.ProcessId, $since, ($process.WorkingSetSize / 1MB))
        }
    }

    $listeners = Get-Listeners
    foreach ($port in $serverPorts) {
        $owner = @($listeners | Where-Object { $_.LocalPort -eq $port } | Select-Object -First 1)
        if ($owner.Count -gt 0) { Write-Host "Cong $port`: MO (PID $($owner[0].OwningProcess))" }
        else { Write-Host "Cong $port`: DONG" }
    }

    try {
        $admin = Invoke-WebRequest -Uri "http://127.0.0.1:$adminPort/admin/login" -UseBasicParsing -TimeoutSec 5
        Write-Host "Trang quan tri HTTP: $($admin.StatusCode)"
    } catch {
        Write-Host "Trang quan tri HTTP: KHONG PHAN HOI"
    }
    if (Test-Path $consoleLog) { Write-Host "Log: $consoleLog (cap nhat $((Get-Item $consoleLog).LastWriteTime.ToString('dd/MM HH:mm:ss')))" }
}

# ------------------------------------------------------------------ bien dich

function Get-ReleaseArgs($jdk, [string]$work) {
    # Bien dich ve Java 8 de server chay duoc voi moi Java >= 8 (khong phu thuoc phien ban JDK dang dung)
    $probeDir = Join-Path $work "probe"
    New-Item -ItemType Directory -Force $probeDir | Out-Null
    $probe = Join-Path $probeDir "Probe.java"
    [IO.File]::WriteAllText($probe, "class Probe {}")
    $code = Invoke-NativeTool -Executable $jdk.Javac -ArgumentText ("--release 8 -nowarn -d {0} {1}" -f (Quote-Arg $probeDir), (Quote-Arg $probe)) -Quiet
    if ($code -eq 0) { return @("--release", "8") }
    Write-Host "JDK nay khong ho tro --release 8; class se chi chay voi Java cung phien ban hoac moi hon JDK $($jdk.Bin)." -ForegroundColor Yellow
    return @()
}

function Build-Module([string]$name, $jdk, [string[]]$releaseArgs, [string]$work) {
    $m = $modules[$name]
    $src = Join-Path $srcRoot $m.Src
    if (-not (Test-Path $src)) { throw "Khong tim thay ma nguon: $src" }
    $files = @(Get-ChildItem -Path $src -Recurse -Filter *.java -File | ForEach-Object FullName)
    if ($files.Count -eq 0) { throw "Thu muc $src khong co file .java" }

    $moduleDir = Join-Path $work $name
    $classes = Join-Path $moduleDir "classes"
    New-Item -ItemType Directory -Force $classes | Out-Null

    # classpath: game server + thu vien, BO jar cu cua chinh module (tranh dung nham class cu da xoa)
    $cp = @(Join-Path $serverRoot "xjGameServer.jar") +
        @(Get-ChildItem $libRoot -Filter *.jar -File | Where-Object { $_.Name -ne $m.Jar } | ForEach-Object FullName)

    $argLines = New-Object System.Collections.Generic.List[string]
    foreach ($a in $releaseArgs) { $argLines.Add($a) }
    foreach ($a in @("-nowarn", "-encoding", "UTF-8", "-cp", (Quote-Arg ($cp -join ";")), "-d", (Quote-Arg $classes))) { $argLines.Add($a) }
    foreach ($f in $files) { $argLines.Add((Quote-Arg $f)) }
    $argFile = Join-Path $moduleDir "javac.args"
    [IO.File]::WriteAllLines($argFile, $argLines.ToArray(), (New-Object Text.UTF8Encoding($false)))

    Write-Host "[$name] bien dich $($files.Count) file..."
    $code = Invoke-NativeTool -Executable $jdk.Javac -ArgumentText (Quote-Arg ("@" + $argFile))
    if ($code -ne 0) { throw "[$name] bien dich that bai (xem loi o tren). Server chua bi thay doi." }

    # ext: va CEService.magicHarmBySkill -> SkillBalance.magicHarm (chi so Phep tinh dung ti le).
    # Class da va nam trong longtinh-ext.jar, duoc nap truoc xjGameServer.jar. Can JDK 24+ (java.lang.classfile).
    if ($name -eq "ext") {
        $patcher = Join-Path $srcRoot "tools\PatchCEService.java"
        if (Test-Path $patcher) {
            $gameJar = Join-Path $serverRoot "xjGameServer.jar"
            $code = Invoke-NativeTool -Executable $jdk.Java -ArgumentText ("{0} {1} {2}" -f (Quote-Arg $patcher), (Quote-Arg $gameJar), (Quote-Arg $classes))
            $patched = Join-Path $classes "hero\expressions\service\CEService.class"
            if ($code -ne 0 -or -not (Test-Path $patched)) {
                Write-Host "[$name] CANH BAO: khong va duoc CEService (can JDK 24+). Ky nang phep se tinh Phep theo cong thuc goc." -ForegroundColor Yellow
            }
        } else {
            Write-Host "[$name] Khong co $patcher - bo qua buoc va CEService." -ForegroundColor Yellow
        }
        # va Trade: ten tab cua hang giap/trang suc tieng Viet (ArmorType.getDesc la tieng Trung -> tab trong)
        $patcher2 = Join-Path $srcRoot "tools\PatchTrade.java"
        if (Test-Path $patcher2) {
            $code = Invoke-NativeTool -Executable $jdk.Java -ArgumentText ("{0} {1} {2}" -f (Quote-Arg $patcher2), (Quote-Arg (Join-Path $serverRoot "xjGameServer.jar")), (Quote-Arg $classes))
            if ($code -ne 0 -or -not (Test-Path (Join-Path $classes "hero\npc\function\system\Trade.class"))) {
                Write-Host "[$name] CANH BAO: khong va duoc Trade. Tab cua hang giap se de trong." -ForegroundColor Yellow
            }
        }
        # va ShareServiceImpl.calPlayerPower -> PlayerPower.calc: Luc chien moi cho cot power_value + Bang Xep Hang
        $patcher3 = Join-Path $srcRoot "tools\PatchSharePower.java"
        if (Test-Path $patcher3) {
            $code = Invoke-NativeTool -Executable $jdk.Java -ArgumentText ("{0} {1} {2}" -f (Quote-Arg $patcher3), (Quote-Arg (Join-Path $serverRoot "xjGameServer.jar")), (Quote-Arg $classes))
            if ($code -ne 0 -or -not (Test-Path (Join-Path $classes "hero\share\service\ShareServiceImpl.class"))) {
                Write-Host "[$name] CANH BAO: khong va duoc ShareServiceImpl. Bang Xep Hang Luc Chien se tinh theo cong thuc goc." -ForegroundColor Yellow
            }
        }
        # va ShareDAO: Bang Xep Hang top 100 (truoc la limit 20/30)
        $patcher4 = Join-Path $srcRoot "tools\PatchShareDAO.java"
        if (Test-Path $patcher4) {
            $code = Invoke-NativeTool -Executable $jdk.Java -ArgumentText ("{0} {1} {2}" -f (Quote-Arg $patcher4), (Quote-Arg (Join-Path $serverRoot "xjGameServer.jar")), (Quote-Arg $classes))
            if ($code -ne 0 -or -not (Test-Path (Join-Path $classes "hero\share\service\ShareDAO.class"))) {
                Write-Host "[$name] CANH BAO: khong va duoc ShareDAO. Bang Xep Hang giu top 20." -ForegroundColor Yellow
            }
        }
        $patcher5 = Join-Path $srcRoot "tools\PatchBag.java"
        if (Test-Path $patcher5) {
            $code = Invoke-NativeTool -Executable $jdk.Java -ArgumentText ("{0} {1} {2}" -f (Quote-Arg $patcher5), (Quote-Arg (Join-Path $serverRoot "xjGameServer.jar")), (Quote-Arg $classes))
            if ($code -ne 0 -or -not (Test-Path (Join-Path $classes "hero\item\service\GoodsServiceImpl.class"))) {
                Write-Host "[$name] CANH BAO: khong va duoc tui 64 o. Tui giu cach mo rong cu." -ForegroundColor Yellow
            }
        }
    }

    # Dong goi jar MOI tu dau (khong dung 'jar uf' -> khong sot class cu da xoa khoi ma nguon)
    $newJar = Join-Path $moduleDir $m.Jar
    $code = Invoke-NativeTool -Executable $jdk.Jar -ArgumentText ("cf {0} -C {1} ." -f (Quote-Arg $newJar), (Quote-Arg $classes))
    if ($code -ne 0 -or -not (Test-Path $newJar)) { throw "[$name] dong goi $($m.Jar) that bai. Server chua bi thay doi." }
    $count = @(Get-ChildItem $classes -Recurse -Filter *.class -File).Count
    Write-Host "[$name] OK: $count class -> $($m.Jar)"
    return $newJar
}

function Remove-OldLibBackups {
    if (-not (Test-Path $libBackupRoot)) { return }
    Get-ChildItem $libBackupRoot -Directory | Sort-Object Name -Descending |
        Select-Object -Skip $keepBackups | Remove-Item -Recurse -Force -ErrorAction SilentlyContinue
}

function Update-Server {
    $names = if ($Module -eq "all") { @($modules.Keys) } else { @($Module) }
    $jdk = Find-Jdk
    Write-Host "JDK: $($jdk.Bin)"
    $work = Join-Path ([IO.Path]::GetTempPath()) ("lt_build_" + [guid]::NewGuid().ToString("N"))
    New-Item -ItemType Directory -Force $work | Out-Null
    try {
        # 1) Bien dich het truoc - loi thi dung tai day, server van chay binh thuong
        $releaseArgs = Get-ReleaseArgs $jdk $work
        $built = [ordered]@{}
        foreach ($name in $names) { $built[$name] = Build-Module $name $jdk $releaseArgs $work }

        # 2) Dung server an toan roi moi thay jar (Windows khoa file jar khi server dang chay)
        Stop-Server
        if ((Get-ServerProcesses).Count -gt 0) { throw "Server chua dung han, khong thay jar." }

        $backupDir = Join-Path $libBackupRoot (Get-Date -Format "yyyyMMdd_HHmmss")
        New-Item -ItemType Directory -Force $backupDir | Out-Null
        foreach ($name in $built.Keys) {
            $target = Join-Path $libRoot $modules[$name].Jar
            if (Test-Path $target) { Copy-Item $target $backupDir -Force }
            Copy-Item $built[$name] $target -Force
        }
        Write-Host "Da thay jar moi (ban cu luu o $backupDir)."
        Update-AdminTokenConfig
        Remove-OldLibBackups

        # 3) Khoi dong; khong len thi tu khoi phuc jar cu
        try {
            Start-Server
            Write-Host "CAP NHAT THANH CONG" -ForegroundColor Green
        } catch {
            $reason = $_.Exception.Message
            Write-Host "Server moi khong khoi dong duoc: $reason" -ForegroundColor Red
            Write-Host "Dang khoi phuc jar cu..." -ForegroundColor Yellow
            Stop-Server -Force
            foreach ($name in $built.Keys) {
                $old = Join-Path $backupDir $modules[$name].Jar
                if (Test-Path $old) { Copy-Item $old (Join-Path $libRoot $modules[$name].Jar) -Force }
            }
            Start-Server
            throw "Cap nhat that bai, da khoi phuc ban cu va chay lai server. Log lan loi: $consolePrevLog"
        }
    } finally {
        Remove-Item $work -Recurse -Force -ErrorAction SilentlyContinue
    }
}

# ------------------------------------------------------------------ menu

function Invoke-Action([string]$name) {
    switch ($name) {
        "Start" { Start-Server }
        "Stop" { Stop-Server }
        "Restart" { Restart-Server }
        "Update" { Update-Server }
        "Status" { Show-Status }
        "Log" { Show-LogTail 40 }
    }
}

if ($Action -ne "Menu") {
    try {
        Invoke-Action $Action
        exit 0
    } catch {
        Write-Host "LOI: $($_.Exception.Message)" -ForegroundColor Red
        exit 1
    }
}

while ($true) {
    Clear-Host
    Write-Host "================ QUAN LY SERVER LONG TINH ================="
    Write-Host "1. Khoi dong server"
    Write-Host "2. Dung server (an toan, luu nhan vat)"
    Write-Host "3. Khoi dong lai"
    Write-Host "4. Cap nhat code (compat + ext + login) va khoi dong lai"
    Write-Host "5. Xem trang thai"
    Write-Host "6. Xem log"
    Write-Host "0. Thoat"
    Write-Host "============================================================"
    $choice = Read-Host "Chon"
    if ($choice -eq "0") { exit 0 }

    try {
        switch ($choice) {
            "1" { Invoke-Action "Start" }
            "2" { Invoke-Action "Stop" }
            "3" { Invoke-Action "Restart" }
            "4" { Invoke-Action "Update" }
            "5" { Invoke-Action "Status" }
            "6" { Invoke-Action "Log" }
            default { Write-Host "Lua chon khong hop le." }
        }
    } catch {
        Write-Host ""
        Write-Host "LOI: $($_.Exception.Message)" -ForegroundColor Red
    }
    Write-Host ""
    Read-Host "Nhan Enter de tiep tuc" | Out-Null
}
