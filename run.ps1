param(
    [string]$DataDirectory = ""
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$output = Join-Path $root "out"
$sources = Get-ChildItem (Join-Path $root "src\main\java") -Recurse -Filter "*.java" |
    ForEach-Object { $_.FullName }

New-Item -ItemType Directory -Force -Path $output | Out-Null
javac --release 17 -encoding UTF-8 -d $output $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

if ([string]::IsNullOrWhiteSpace($DataDirectory)) {
    java -cp $output com.codenova.hospital.Main
} else {
    java -cp $output com.codenova.hospital.Main $DataDirectory
}
