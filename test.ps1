param([string]$Game="D:\Starsector\Starsector")
Set-Location $PSScriptRoot
$b="$Game\jre\bin"
$cp="ExpandedUI/jars/ExpandedUI.jar;build;$Game\starsector-core\*"
& "$b\javac" --release 17 -cp $cp -d build tests/Test.java
if ($LASTEXITCODE) {throw "Compile error"}
& "$b\java" -ea -noverify -cp $cp expandedui.Test real
if ($LASTEXITCODE) {throw "Test failed"}
if(Test-Path "$Game\jdk-28+29\bin\java.exe"){
    & "$Game\jdk-28+29\bin\java" -ea -cp $cp expandedui.Test
    if ($LASTEXITCODE) {throw "Java 28 test failed"}
}
