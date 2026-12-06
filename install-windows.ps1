$ErrorActionPreference = 'Stop'
$folder = Join-Path $env:LOCALAPPDATA 'Game Helper'
New-Item -ItemType Directory -Force $folder | Out-Null
$exe = Join-Path $folder 'GameHelperMonitor.exe'
$source = Join-Path $PSScriptRoot 'GameHelperMonitor.exe'
if ([IO.Path]::GetFullPath($source) -ne [IO.Path]::GetFullPath($exe)) {
    Get-Process GameHelperMonitor -ErrorAction SilentlyContinue | Where-Object Path -eq $exe | Stop-Process
    Copy-Item -LiteralPath $source -Destination $exe -Force
}
New-ItemProperty -Path 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Run' -Name 'UltraBar Game Helper' -Value ('"'+$exe+'"') -PropertyType String -Force | Out-Null
Start-Process -FilePath $exe -WindowStyle Hidden
