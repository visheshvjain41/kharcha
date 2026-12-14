$ErrorActionPreference = 'Stop'
$installed = @(adb shell pm list packages)
if ($LASTEXITCODE -ne 0) { throw 'Connect and authorize one physical phone, then retry.' }
$ids = @($installed | ForEach-Object { $_.Trim() -replace '^package:', '' })
$chosen = @()
foreach ($label in 'Zomato','Swiggy','Blinkit','Uber','Rapido','FamPay','Kotak') {
    Read-Host "Open $label on the phone, then press Enter (or type skip)" | Set-Variable answer
    if ($answer -eq 'skip') { continue }
    $focus = adb shell dumpsys activity activities | Select-String 'mResumedActivity|topResumedActivity'
    $focus | Out-Host
    $id = Read-Host "Enter the foreground package for $label shown above, or leave blank to skip"
    if (!$id) { continue }
    if ($id -notmatch '^[A-Za-z][A-Za-z0-9_.]+$' -or $id -notin $ids -or !(($focus -join ' ') -match ('\s' + [regex]::Escape($id) + '/'))) { throw 'Package not verified as installed and resumed.' }
    $chosen += $id
}
if (!$chosen) { throw 'No verified packages selected.' }
$csv = ($chosen | Select-Object -Unique) -join ','
Set-Content -Encoding utf8 -LiteralPath (Join-Path $PSScriptRoot 'app/src/debug/res/values/packages.xml') -Value "<resources><string name=`"verified_packages`" translatable=`"false`">$csv</string></resources>"
Write-Output "Configured $csv. Rebuild the debug APK."
