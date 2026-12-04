# Tao ban client tro toi IP may chu khac (de choi tren dien thoai / may khac trong mang LAN)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem
$root = Split-Path -Parent $PSScriptRoot
$ips = [System.Net.Dns]::GetHostAddresses([System.Net.Dns]::GetHostName()) | Where-Object { $_.AddressFamily -eq 'InterNetwork' } | ForEach-Object { $_.IPAddressToString }
Write-Host ("IP cua may nay: " + ($ips -join ', ')) -ForegroundColor Cyan
$ip = Read-Host 'Nhap IP may chay server'
if (-not $ip) { exit }
$src = Join-Path $root 'client\LongTinh.jar'
$dst = Join-Path $root ("client\LongTinh_{0}.jar" -f $ip)
if (Test-Path $dst) { Remove-Item $dst -Force }
$in = [System.IO.Compression.ZipFile]::OpenRead($src)
$out = [System.IO.Compression.ZipFile]::Open($dst, 'Create')
# MANIFEST phai nam dau tien trong file jar
$e = $in.GetEntry('META-INF/MANIFEST.MF')
$r = New-Object IO.StreamReader($e.Open()); $mf = $r.ReadToEnd(); $r.Close()
$mf = [regex]::Replace($mf, '(?m)^EMU_LANDURL:.*$', ('EMU_LANDURL: {0}:7000/xj_login/xj_login' -f $ip))
$n = $out.CreateEntry('META-INF/MANIFEST.MF')
$w = New-Object IO.StreamWriter($n.Open(), (New-Object Text.UTF8Encoding($false))); $w.Write($mf); $w.Close()
foreach ($x in $in.Entries) {
    if ($x.FullName -eq 'META-INF/MANIFEST.MF') { continue }
    $ne = $out.CreateEntry($x.FullName)
    if ($x.FullName.EndsWith('/')) { continue }
    $is = $x.Open(); $os = $ne.Open(); $is.CopyTo($os); $os.Close(); $is.Close()
}
$out.Dispose(); $in.Dispose()
$size = (Get-Item $dst).Length
$jad = Get-Content (Join-Path $root 'client\LongTinh.jad') -Raw
$jad = $jad -replace '(?m)^MIDlet-Jar-Size:.*$', "MIDlet-Jar-Size: $size" -replace '(?m)^MIDlet-Jar-URL:.*$', ("MIDlet-Jar-URL: LongTinh_{0}.jar" -f $ip) -replace '(?m)^EMU_LANDURL:.*$', ('EMU_LANDURL: {0}:7000/xj_login/xj_login' -f $ip)
Set-Content -Path (Join-Path $root ("client\LongTinh_{0}.jad" -f $ip)) -Value $jad -Encoding ASCII
Write-Host "Da tao client\LongTinh_$ip.jar va .jad" -ForegroundColor Green
Write-Host 'Nho mo Windows Firewall cho cong TCP 7000 va 6751.' -ForegroundColor Yellow
Read-Host 'Nhan Enter de dong'
