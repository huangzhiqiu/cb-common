[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$ProjectDir,

    [switch]$RunValidate
)

$ErrorActionPreference = 'Stop'

function Write-Ok($m)   { Write-Host "[OK]   $m" -ForegroundColor Green }
function Write-Warn($m) { Write-Host "[WARN] $m" -ForegroundColor Yellow }
function Write-Bad($m)  { Write-Host "[FAIL] $m" -ForegroundColor Red }

if (-not (Test-Path -LiteralPath $ProjectDir)) {
    Write-Bad "Project directory not found: $ProjectDir"
    exit 2
}

# 1) JDK / Maven
$java = (& java -version 2>&1 | Select-Object -First 1)
if ($LASTEXITCODE -eq 0) { Write-Ok "Java: $java" }
else { Write-Bad "java not found or JDK error"; exit 1 }

$mvn = (& mvn -v 2>&1 | Select-Object -First 1)
if ($LASTEXITCODE -eq 0) { Write-Ok "Maven: $mvn" }
else { Write-Bad "mvn not found"; exit 1 }

# 2) Root pom version (supports ${revision} and literal version)
$pom = Join-Path $ProjectDir 'pom.xml'
if (Test-Path -LiteralPath $pom) {
    [xml]$xml = Get-Content -LiteralPath $pom -Raw
    $version = $xml.project.version
    if (-not $version) { $version = $xml.project.properties.revision }
    if ($version) { Write-Ok "Root pom version: $version" }
    else { Write-Warn "Cannot resolve version from root pom (may be CI-injected)." }
}
else {
    Write-Warn "pom.xml not found: $pom"
}

# 3) Git working tree (report only; never commit)
if (Test-Path -LiteralPath (Join-Path $ProjectDir '.git')) {
    $dirty = @(git -C $ProjectDir status --porcelain)
    if ($dirty.Count -gt 0) {
        Write-Warn "Working tree has $($dirty.Count) uncommitted change(s); confirm before release."
        $dirty | Select-Object -First 20 | ForEach-Object { Write-Host "    $_" }
    }
    else {
        Write-Ok "Working tree clean."
    }
}
else {
    Write-Warn "Not a Git repository; skipping working-tree check."
}

# 4) Optional Maven validate (only when user explicitly passes -RunValidate)
if ($RunValidate) {
    Write-Host "Running: mvn -q -N validate" -ForegroundColor Cyan
    Push-Location $ProjectDir
    try {
        & mvn -q -N validate
        if ($LASTEXITCODE -ne 0) { Write-Bad "mvn validate failed"; exit 1 }
        Write-Ok "validate passed."
    }
    finally { Pop-Location }
}

Write-Host ""
Write-Host "Read-only check finished. deploy/commit/push require explicit user confirmation." -ForegroundColor Cyan
exit 0
