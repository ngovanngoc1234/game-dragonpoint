# Ham dung chung cho cau hinh chua mat khau / token (dot-source: . "$PSScriptRoot\CauHinhBiMat.ps1").
# Cac file that (server.xml, gm.xml, share.xml, gateway.local.properties) KHONG dua len git;
# git chi giu ban mau *.example. File nay chi dung ky tu ASCII (PowerShell 5.1 doc dung khi khong co BOM).
# Chay truc tiep (ChayServer.bat): powershell -File tools\CauHinhBiMat.ps1 -InitAdminToken <thu_muc_server>
param([string]$InitAdminToken = "")

$script:SecretMinTokenLength = 32
$script:SecretConfigFiles = @(
    'conf\server.xml',
    'service\gm.xml',
    'service\share.xml',
    'conf\gateway.local.properties'
)

# Tao file that tu ban mau neu chua co. Tra ve danh sach file vua tao.
function Initialize-SecretConfigFiles([string]$serverRoot) {
    $created = @()
    foreach ($rel in $script:SecretConfigFiles) {
        $target = Join-Path $serverRoot $rel
        $example = "$target.example"
        if (-not (Test-Path $target) -and (Test-Path $example)) {
            Copy-Item $example $target
            $created += $rel
        }
    }
    return $created
}

# Danh sach file that con thieu (chua chay CaiDat_Database.bat).
function Get-MissingSecretConfigFiles([string]$serverRoot) {
    return @($script:SecretConfigFiles | Where-Object { -not (Test-Path (Join-Path $serverRoot $_)) })
}

# File nao con mat khau mau DOI_MAT_KHAU_DB (chua chay CaiDat_Database.bat).
function Get-PlaceholderSecretConfigFiles([string]$serverRoot) {
    return @($script:SecretConfigFiles | Where-Object {
        $p = Join-Path $serverRoot $_
        (Test-Path $p) -and ([IO.File]::ReadAllText($p) -match 'DOI_MAT_KHAU_DB')
    })
}

# Chuoi ngau nhien an toan (chu + so), mac dinh 48 ky tu.
function New-AdminToken([int]$length = 48) {
    $chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    $bytes = New-Object byte[] 1
    $sb = New-Object Text.StringBuilder
    try {
        while ($sb.Length -lt $length) {
            $rng.GetBytes($bytes)
            # bo cac gia tri >= 248 de moi ky tu co xac suat bang nhau (248 = 4 * 62)
            if ($bytes[0] -lt 248) { [void]$sb.Append($chars[$bytes[0] % $chars.Length]) }
        }
    } finally { $rng.Dispose() }
    return $sb.ToString()
}

function Read-PropertiesText([string]$path) {
    if (-not (Test-Path $path)) { return "" }
    return [IO.File]::ReadAllText($path, [Text.Encoding]::UTF8)
}

function Get-PropertyValue([string]$path, [string]$key) {
    # chap nhan ca "key=value", "key = value", "key: value" (giong java.util.Properties)
    $m = [regex]::Match((Read-PropertiesText $path), '(?m)^[ \t]*' + [regex]::Escape($key) + '[ \t]*[=:][ \t]*([^\r\n]*)')
    if ($m.Success) { return $m.Groups[1].Value.Trim() }
    return ""
}

# Ghi key=value. Ham KHONG tu escape: nguoi goi phai doi \ thanh \\ neu can. Them dong moi neu chua co.
function Set-PropertyValue([string]$path, [string]$key, [string]$value) {
    $text = Read-PropertiesText $path
    $nl = if ($text.Contains("`r`n")) { "`r`n" } else { "`n" }
    $pattern = '(?m)^[ \t]*' + [regex]::Escape($key) + '[ \t]*[=:][^\r\n]*'
    if ($text -match $pattern) {
        $text = [regex]::Replace($text, $pattern, { param($m) "$key=$value" })
    } else {
        if ($text.Length -gt 0 -and -not $text.EndsWith("`n")) { $text += $nl }
        $text += "$key=$value$nl"
    }
    [IO.File]::WriteAllText($path, $text, (New-Object Text.UTF8Encoding($false)))
}

function Test-AdminTokenStrong([string]$token) {
    return ($null -ne $token) -and ($token.Trim().Length -ge $script:SecretMinTokenLength)
}

# Dam bao gateway.local.properties co token quan tri du manh. Thu tu uu tien:
#   1) $requested (tham so -AdminToken), phai >= 32 ky tu
#   2) token da co trong gateway.local.properties
#   3) token cu trong gateway.properties (chuyen sang tu ban cu) neu du manh
#   4) tao token ngau nhien moi
# Dong thoi chuyen db_password cu tu gateway.properties neu file local con mat khau mau.
# Tra ve @{ Token = ...; Source = 'requested'|'existing'|'migrated'|'generated' }.
function Initialize-AdminToken([string]$serverRoot, [string]$requested = "") {
    # Chi tao gateway.local.properties; cac file XML thieu thi de nguoi dung chay CaiDat_Database.bat
    $localCfg = Join-Path $serverRoot 'conf\gateway.local.properties'
    if (-not (Test-Path $localCfg) -and (Test-Path "$localCfg.example")) { Copy-Item "$localCfg.example" $localCfg }
    $legacyCfg = Join-Path $serverRoot 'conf\gateway.properties'

    $localPass = Get-PropertyValue $localCfg 'db_password'
    $legacyPass = Get-PropertyValue $legacyCfg 'db_password'
    if ((-not $localPass -or $localPass -eq 'DOI_MAT_KHAU_DB') -and $legacyPass) {
        Set-PropertyValue $localCfg 'db_password' $legacyPass
    }

    if ($requested.Trim()) {
        if (-not (Test-AdminTokenStrong $requested)) {
            throw "Token quan tri moi phai co it nhat $($script:SecretMinTokenLength) ky tu."
        }
        Set-PropertyValue $localCfg 'topup_admin_token' $requested.Trim()
        return @{ Token = $requested.Trim(); Source = 'requested' }
    }
    $current = Get-PropertyValue $localCfg 'topup_admin_token'
    if (Test-AdminTokenStrong $current) { return @{ Token = $current; Source = 'existing' } }
    $legacy = Get-PropertyValue $legacyCfg 'topup_admin_token'
    if (Test-AdminTokenStrong $legacy) {
        Set-PropertyValue $localCfg 'topup_admin_token' $legacy
        return @{ Token = $legacy; Source = 'migrated' }
    }
    $token = New-AdminToken
    Set-PropertyValue $localCfg 'topup_admin_token' $token
    return @{ Token = $token; Source = 'generated' }
}

# Goi bang -File (khong phai dot-source): tao/kiem tra token roi thoat; loi -> ma thoat 1.
if ($InitAdminToken) {
    $ErrorActionPreference = 'Stop'   # loi (vd o dia khong ton tai) -> chi in mot dong o catch
    try {
        [void](Initialize-AdminToken $InitAdminToken)
        exit 0
    } catch {
        Write-Host $_.Exception.Message
        exit 1
    }
}
