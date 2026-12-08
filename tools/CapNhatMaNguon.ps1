# Cap nhat ma nguon server (compat + ext + login) va khoi dong lai.
# Toan bo logic nam trong QuanLyServer.ps1 (bien dich truoc, dung server an toan, sao luu jar cu, tu khoi phuc neu loi).
# Vd: CapNhatMaNguon.ps1                 -> cap nhat ca 3 module
#     CapNhatMaNguon.ps1 -Module login   -> chi cap nhat longtinh-login.jar
#     CapNhatMaNguon.ps1 -AdminToken <chuoi_it_nhat_32_ky_tu> -> doi token trang quan tri
[CmdletBinding()]
param(
    [string]$AdminToken = "",
    [ValidateSet("all", "login", "ext", "compat")]
    [string]$Module = "all"
)
& (Join-Path $PSScriptRoot "QuanLyServer.ps1") -Action Update -AdminToken $AdminToken -Module $Module
exit $LASTEXITCODE
