# Build lai client J2ME (client\LongTinh.jar + .jad) tu source\client_src.
# Chay: powershell -ExecutionPolicy Bypass -File tools\BuildClient.ps1 [-Out LongTinh] [-LandUrl 127.0.0.1:7000/xj_login/xj_login]
# Can JDK 8+ (javac). Tai nguyen (anh, map, am thanh) lay tu jar client hien co (-Base), chi thay phan .class.
# -Scale auto|1|2|3|4|6 : phong to man hinh (auto = tu chon theo kich thuoc cua so), -ScaleFilter sharp|pixel
# -HdDir: thu muc anh HD x3 (tao bang tools\TaoAnhHD.bat) - goi vao jar duoi /hd/ ; -HdDir none de bo qua
# -Font auto|small|medium|large : co chu menu ; -Smooth on|off : ve them khung hinh trung gian cho di chuyen muot
# Mapfull chi gom artwork da dang ky toa do; ID khong co anh se dung renderer tile cu.
param([string]$Out = 'LongTinh', [string]$Base = '', [string]$LandUrl = '', [string]$Scale = 'auto', [string]$ScaleFilter = 'sharp', [string]$HdDir = '', [string]$Hd = 'on', [string]$Font = 'auto', [string]$Smooth = 'on', [string]$MapFullDir = '')
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root 'source'
$client = Join-Path $root 'client'
$tmp = Join-Path $env:TEMP ('lt_client_' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force "$tmp\stubs", "$tmp\cls", "$tmp\tool" | Out-Null
try {

$javac = (Get-Command javac -ErrorAction SilentlyContinue).Source
if (-not $javac) { $javac = Get-ChildItem "$env:ProgramFiles\Java" -Recurse -Filter javac.exe -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName }
if (-not $javac) { throw 'Khong tim thay javac (can cai JDK).' }
if (-not $Base) { $Base = Join-Path $client 'LongTinh.jar' }
if (-not $MapFullDir) { $MapFullDir = Join-Path $root 'client_mapfull_aligned' }
if (-not (Test-Path $Base)) { throw "Khong co jar goc de lay tai nguyen: $Base" }

Write-Host '[1/3] Bien dich thu vien MIDP gia lap...'
$stubs = Get-ChildItem -Recurse (Join-Path $src 'tools\midp_stubs_src') -Filter *.java | ForEach-Object FullName
# danh sach file ghi ra @argfile (tranh lenh qua dai khi so file tang len)
function Write-ArgFile([string]$path, [string[]]$files) {
    [IO.File]::WriteAllLines($path, [string[]]($files | ForEach-Object { '"' + $_.Replace('\', '/') + '"' }), (New-Object Text.UTF8Encoding($false)))
}
Write-ArgFile "$tmp\stubs.args" $stubs
& $javac --release 8 -nowarn -encoding UTF-8 -d "$tmp\stubs" "@$tmp\stubs.args"
if ($LASTEXITCODE -ne 0) { throw 'Loi bien dich stubs' }

Write-Host '[2/3] Bien dich client...'
$files = Get-ChildItem -Recurse (Join-Path $src 'client_src') -Filter *.java | ForEach-Object FullName
Write-ArgFile "$tmp\client.args" $files
& $javac --release 8 -nowarn -encoding UTF-8 -cp "$tmp\stubs" -d "$tmp\cls" "@$tmp\client.args"
if ($LASTEXITCODE -ne 0) { throw 'Loi bien dich client' }

# bo anh HD x2 tao san tu bo x3 (man hinh phong to x2 nap thang, khong thu nho luc choi)
$hd2Dir = Join-Path $root 'client_hd2'
$hd15Dir = Join-Path $root 'client_hd15'
$hdSrc = $HdDir; if (-not $hdSrc) { $hdSrc = Join-Path $root 'client_hd' }
if ($hdSrc -ne 'none' -and (Test-Path $hdSrc)) {
    Write-Host '      Tao bo anh HD x2...'
    & $javac -nowarn -encoding UTF-8 -d "$tmp\tool" (Join-Path $src 'tools\HdDownscale.java')
    if ($LASTEXITCODE -ne 0) { throw 'Loi bien dich HdDownscale' }
    $java = Join-Path (Split-Path -Parent $javac) 'java.exe'
    if (-not (Test-Path $java)) { $java = 'java' }
    & $java -cp "$tmp\tool" HdDownscale (Resolve-Path $hdSrc).Path $hd2Dir $hd15Dir
    if ($LASTEXITCODE -ne 0) { throw 'Loi tao anh HD x2' }
}

Write-Host '[3/3] Dong goi...'
Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem
$jarPath = Join-Path $client "$Out.jar"
$tmpJar = "$jarPath.tmp"
if (Test-Path $tmpJar) { Remove-Item $tmpJar }
$zin = [IO.Compression.ZipFile]::OpenRead($Base)
$zout = [IO.Compression.ZipFile]::Open($tmpJar, 'Create')
try {
    # Manifest truoc tien, giu nguyen tru EMU_LANDURL neu duoc chi dinh
    $mf = $zin.GetEntry('META-INF/MANIFEST.MF')
    $sr = New-Object IO.StreamReader($mf.Open()); $mtext = $sr.ReadToEnd(); $sr.Close()
    if ($LandUrl) { $mtext = [regex]::Replace($mtext, '(?m)^EMU_LANDURL:.*$', "EMU_LANDURL: $LandUrl") }
    $mtext = [regex]::Replace($mtext, '(?m)^LT-Scale(Filter)?:.*\r?\n', '')
    $mtext = [regex]::Replace($mtext, '(?m)^LT-(HD|Font|Smooth):.*\r?\n', '')
    $mtext = $mtext.TrimEnd() + "`r`nLT-Scale: $Scale`r`nLT-ScaleFilter: $ScaleFilter`r`nLT-HD: $Hd`r`nLT-Font: $Font`r`nLT-Smooth: $Smooth`r`n`r`n"
    $e = $zout.CreateEntry('META-INF/MANIFEST.MF'); $w = New-Object IO.StreamWriter($e.Open(), (New-Object Text.UTF8Encoding($false))); $w.Write($mtext); $w.Close()
    # anh HD (the gioi ve o do phan giai that)
    if (-not $HdDir) { $HdDir = Join-Path $root 'client_hd' }
    $addHd = ($HdDir -ne 'none' -and (Test-Path $HdDir))
    $addMapFull = Test-Path -LiteralPath $MapFullDir
    $seen = @{}
    foreach ($en in $zin.Entries) {
        if ($en.FullName -eq 'META-INF/MANIFEST.MF' -or $en.FullName.EndsWith('.class') -or $en.FullName.EndsWith('/')) { continue }
        # anh HD se lay lai tu HdDir -> bo ban cu trong jar goc (truoc day bi chep 2 lan, jar phinh gap doi moi lan build)
        if ($addHd -and ($en.FullName.StartsWith('hd/') -or $en.FullName.StartsWith('hd2/') -or $en.FullName.StartsWith('hd15/'))) { continue }
        if ($addMapFull -and $en.FullName.StartsWith('mapfull/')) { continue }
        if ($en.FullName.StartsWith('uiskin/')) { continue }   # skin anh lay lai tu source\client_res
        if ($seen.ContainsKey($en.FullName)) { continue }   # bo muc trung ten (jar cu da bi nhan doi)
        $seen[$en.FullName] = $true
        $ne = $zout.CreateEntry($en.FullName); $a = $en.Open(); $b = $ne.Open(); $a.CopyTo($b); $b.Close(); $a.Close()
    }
    if ($addHd) {
        $hdRoot = (Resolve-Path $HdDir).Path
        $hdCount = 0
        foreach ($f in Get-ChildItem -Recurse $hdRoot -File -Filter *.png) {
            $rel = 'hd/' + $f.FullName.Substring($hdRoot.Length + 1).Replace('\', '/')
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zout, $f.FullName, $rel, [IO.Compression.CompressionLevel]::NoCompression) | Out-Null
            $hdCount++
        }
        Write-Host "      + $hdCount anh HD tu $hdRoot"
        if (Test-Path $hd2Dir) {
            $hd2Root = (Resolve-Path $hd2Dir).Path
            $hd2Count = 0
            foreach ($f in Get-ChildItem -Recurse $hd2Root -File -Filter *.png) {
                $rel = 'hd2/' + $f.FullName.Substring($hd2Root.Length + 1).Replace('\', '/')
                [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zout, $f.FullName, $rel, [IO.Compression.CompressionLevel]::NoCompression) | Out-Null
                $hd2Count++
            }
            Write-Host "      + $hd2Count anh HD x2 tu $hd2Root"
        }
        if (Test-Path $hd15Dir) {
            $hd15Root = (Resolve-Path $hd15Dir).Path
            $hd15Count = 0
            foreach ($f in Get-ChildItem -Recurse $hd15Root -File -Filter *.png) {
                $rel = 'hd15/' + $f.FullName.Substring($hd15Root.Length + 1).Replace('\', '/')
                [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zout, $f.FullName, $rel, [IO.Compression.CompressionLevel]::NoCompression) | Out-Null
                $hd15Count++
            }
            Write-Host "      + $hd15Count anh HD x1.5 tu $hd15Root"
        }
    }
    if ($addMapFull) {
        $mapRoot = (Resolve-Path $MapFullDir).Path
        $mapCount = 0
        foreach ($f in Get-ChildItem -LiteralPath $mapRoot -Recurse -File | Where-Object { $_.Extension -eq '.png' -or $_.Name -eq 'ids.txt' }) {
            $rel = 'mapfull/' + $f.FullName.Substring($mapRoot.Length + 1).Replace('\', '/')
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zout, $f.FullName, $rel, [IO.Compression.CompressionLevel]::Optimal) | Out-Null
            $mapCount++
        }
        Write-Host "      + $mapCount tai nguyen ban do tu $mapRoot"
    }
    # skin anh 9 manh cho UiSkin (source\client_res\uiskin, sinh bang source\tools\gen_uiskin.py)
    $resDir = Join-Path $root 'source\client_res'
    if (Test-Path $resDir) {
        $resRoot = (Resolve-Path $resDir).Path
        $resCount = 0
        foreach ($f in Get-ChildItem -Recurse $resRoot -File) {
            $rel = $f.FullName.Substring($resRoot.Length + 1).Replace('\', '/')
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zout, $f.FullName, $rel) | Out-Null
            $resCount++
        }
        Write-Host "      + $resCount anh skin giao dien tu $resRoot"
    }
    $clsRoot = (Resolve-Path "$tmp\cls").Path
    foreach ($f in Get-ChildItem -Recurse $clsRoot -File) {
        $rel = $f.FullName.Substring($clsRoot.Length + 1).Replace('\', '/')
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zout, $f.FullName, $rel) | Out-Null
    }
} finally { $zout.Dispose(); $zin.Dispose() }
try { Move-Item -Force $tmpJar $jarPath -ErrorAction Stop }
catch {
    # jar dang mo trong emulator -> ghi ra ten khac
    $orig = $Out; $moved = $false
    foreach ($suffix in @('_moi', '_moi2', '_moi3', '_moi4')) {
        $Out = $orig + $suffix
        $jarPath = Join-Path $client "$Out.jar"
        try { Move-Item -Force $tmpJar $jarPath -ErrorAction Stop; $moved = $true; break } catch { }
    }
    if (-not $moved) { throw 'Cac file jar client deu dang bi emulator mo. Dong emulator roi build lai.' }
    Write-Host "$orig.jar dang duoc emulator su dung, ghi ra $Out.jar (dong emulator roi build lai de thay ban chinh)" -ForegroundColor Yellow
}
$size = (Get-Item $jarPath).Length
$land = [regex]::Match($mtext, '(?m)^EMU_LANDURL:\s*(.*)$').Groups[1].Value.Trim()
$jad = @"
MIDlet-1: Long Tinh,/icon.png,game.CMidlet
MIDlet-Jar-Size: $size
MIDlet-Jar-URL: $Out.jar
MIDlet-Name: Long Tinh
MIDlet-Vendor: Long Tinh
MIDlet-Version: 3.0.1
MicroEdition-Configuration: CLDC-1.1
MicroEdition-Profile: MIDP-2.0
EMU_LANDURL: $land
LT-Scale: $Scale
LT-ScaleFilter: $ScaleFilter
LT-HD: $Hd
LT-Font: $Font
LT-Smooth: $Smooth
"@
[IO.File]::WriteAllText((Join-Path $client "$Out.jad"), $jad.Replace("`r`n", "`n"), (New-Object Text.UTF8Encoding($false)))
Write-Host "Xong: $jarPath ($size byte)" -ForegroundColor Green
} finally {
    # don thu muc tam ca khi build loi (truoc day bi bo lai trong %TEMP% moi lan loi)
    Remove-Item -Recurse -Force $tmp -ErrorAction SilentlyContinue
    if ($tmpJar -and (Test-Path $tmpJar)) { Remove-Item -Force $tmpJar -ErrorAction SilentlyContinue }
}
