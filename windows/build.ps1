$ErrorActionPreference="Stop"
$png=[Convert]::FromBase64String((Get-Content -Raw windows/cat.png.b64))
[IO.File]::WriteAllBytes("$pwd/cat.png",$png)
[byte[]]$ico=@(0,0,1,0,1,0,180,180,0,0,1,0,32,0)
[IO.File]::WriteAllBytes("$pwd/cat.ico",($ico+[BitConverter]::GetBytes([int]$png.Length)+[BitConverter]::GetBytes([int]22)+$png))
$csc="$env:WINDIR/Microsoft.NET/Framework64/v4.0.30319/csc.exe"
& $csc /nologo /codepage:65001 /target:winexe /platform:x64 /optimize+ /win32icon:cat.ico /resource:cat.png,cat /out:dist/NEXORA.exe /r:System.Windows.Forms.dll /r:System.Drawing.dll windows/Engine.cs windows/Desktop.cs windows/Views.cs
if($LASTEXITCODE) { throw "C# build failed" }
Copy-Item windows/LEIA-ME.txt dist/
Copy-Item dist smoke-app -Recurse
Push-Location smoke-app
$p=Start-Process -FilePath .\NEXORA.exe -ArgumentList '--test' -PassThru
if (!$p.WaitForExit(45000)) { $p.Kill(); throw "Test timeout" }
Get-Content test.log
if ($p.ExitCode -ne 0) { throw "Desktop test failed" }
Pop-Location
Get-FileHash dist/NEXORA.exe
