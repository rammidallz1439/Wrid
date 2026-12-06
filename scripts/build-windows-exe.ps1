$ErrorActionPreference = 'Stop'
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'JDK not found on PATH. Install JDK 25.' }
if (-not (Get-Command jpackage -ErrorAction SilentlyContinue)) { throw 'jpackage not found. Ensure a full JDK 25 is on PATH.' }
if (-not (Get-Command candle -ErrorAction SilentlyContinue) -or -not (Get-Command light -ErrorAction SilentlyContinue)) {
    throw 'WiX Toolset 3.x not found on PATH. Install WiX 3.x, then reopen PowerShell.'
}
gradle clean jpackageApp
Write-Host 'Installer output: build/installer/'
