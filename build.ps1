param([string]$Game="D:\Starsector\Starsector")
$ErrorActionPreference="Stop"
Set-Location $PSScriptRoot
$b="$Game\jre\bin"
$c="$Game\starsector-core"
$cp="$c\starfarer.api.jar;$c\json.jar;$c\log4j-1.2.9.jar;$c\starfarer_obf.jar;$c\fs.common_obf.jar;$c\lwjgl.jar"
$out="$PSScriptRoot/build/"+[guid]::NewGuid()
New-Item -ItemType Directory -Path $out | Out-Null
& "$b\javac.exe" --release 17 -cp $cp -d $out src/Plugin.java src/Limits.java src/BlueprintRows.java src/BlueprintTabs.java
if ($LASTEXITCODE) {throw "Compilation failed"}
& "$b\jar.exe" --create --file ExpandedUI/jars/ExpandedUI.jar --date=2026-01-01T00:00:00Z -C $out expandedui
if ($LASTEXITCODE) {throw "Packaging failed"}
$version=(Get-Content ExpandedUI/mod_info.json -Raw | ConvertFrom-Json).version
$files=@(
    'ExpandedUI/mod_info.json'
    'ExpandedUI/data/config/expanded_ui.json'
    'ExpandedUI/data/config/LunaSettings.csv'
    'ExpandedUI/jars/ExpandedUI.jar'
)
$zip=[IO.Compression.ZipFile]::Open("$out/ExpandedUI.zip",'Create')
try {
    foreach ($file in $files) {
        $entry=$zip.CreateEntry($file)
        $entry.LastWriteTime=[DateTimeOffset]'2026-01-01T00:00:00Z'
        $stream=$entry.Open()
        try { $stream.Write([IO.File]::ReadAllBytes((Resolve-Path $file).Path)) }
        finally { $stream.Dispose() }
    }
} finally { $zip.Dispose() }
Copy-Item "$out/ExpandedUI.zip" "ExpandedUI-$version.zip" -Force
