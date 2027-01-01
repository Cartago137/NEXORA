$ErrorActionPreference="Stop"
Copy-Item windows\LEIA-ME.txt dist/
Copy-Item dist smoke-app -Recurse
Push-Location smoke-app
$p=Start-Process -FilePath .\NEXORA.exe -ArgumentList '--test' -PassThru
if (!$p.WaitForExit(45000)) { $p.Kill(); throw "Test timeout" }
Get-Content test.log
if ($p.ExitCode -ne 0) { throw "Desktop test failed" }
Pop-Location
Get-FileHash dist\NEXORA.exe
