# 用本机 Edge/Chrome 无头模式把海报 HTML 导出为 2x PNG。
# 用法：
#   .\export-png.ps1 -Html ".\poster.html" -Out ".\poster.png"
#   .\export-png.ps1 -Html ".\poster.html" -Out ".\poster.png" -Height 2000
# 说明：无头截图只截取 window-size 视口；内容被截断就增大 -Height，
#       底部留白过多就减小 -Height。导出后务必打开 PNG 人工验收。
# 注意：不要加 --virtual-time-budget，它可能让截图在布局/字体完成前触发。

param(
    [Parameter(Mandatory = $true)][string]$Html,
    [Parameter(Mandatory = $true)][string]$Out,
    [int]$Width = 1280,
    [int]$Height = 1800,
    [int]$Scale = 2,
    [int]$Retries = 2
)

$ErrorActionPreference = "Continue"

if (-not (Test-Path -LiteralPath $Html)) {
    Write-Error "HTML 不存在: $Html"
    exit 1
}

$outDir = Split-Path -Parent $Out
if ($outDir -and -not (Test-Path -LiteralPath $outDir)) {
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
}

$candidates = @(
    "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe",
    "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe",
    "$env:ProgramFiles\Google\Chrome\Application\chrome.exe",
    "${env:ProgramFiles(x86)}\Google\Chrome\Application\chrome.exe",
    "$env:LOCALAPPDATA\Google\Chrome\Application\chrome.exe"
)
$browser = $candidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
if (-not $browser) {
    Write-Error "未找到 Edge/Chrome，请用浏览器手动截图或打印为 PDF。"
    exit 2
}

# 用绝对路径构造 file URI，避免 Resolve-Path 带 PowerShell provider 前缀。
$fullHtml = [System.IO.Path]::GetFullPath($Html)
$uri = ([System.Uri]$fullHtml).AbsoluteUri

function Get-PngDimensions {
    param([string]$Path)
    if (-not (Test-Path -LiteralPath $Path)) { return $null }
    try {
        $b = [System.IO.File]::ReadAllBytes($Path)
        if ($b.Length -ge 24 -and $b[0] -eq 0x89 -and $b[1] -eq 0x50) {
            $w = $b[16] * 16777216 + $b[17] * 65536 + $b[18] * 256 + $b[19]
            $h = $b[20] * 16777216 + $b[21] * 65536 + $b[22] * 256 + $b[23]
            return @{ W = $w; H = $h; Bytes = $b.Length }
        }
    } catch { }
    return $null
}

$expectedW = $Width * $Scale
$last = $null

for ($attempt = 1; $attempt -le ($Retries + 1); $attempt++) {
    if (Test-Path -LiteralPath $Out) { Remove-Item -LiteralPath $Out -Force }

    # 独立 profile，避免转发到已运行的 Edge/Chrome 实例；每次重试换新目录。
    $profileDir = Join-Path $env:TEMP ("kp-edge-{0}-{1}" -f $attempt, [guid]::NewGuid().ToString("N"))

    $argList = @(
        "--headless=new",
        "--disable-gpu",
        "--no-sandbox",
        "--hide-scrollbars",
        "--no-first-run",
        "--no-default-browser-check",
        "--user-data-dir=$profileDir",
        "--force-device-scale-factor=$Scale",
        "--window-size=$Width,$Height",
        "--screenshot=$Out",
        $uri
    )

    & $browser @argList 2>$null
    Start-Sleep -Seconds 3

    $dim = Get-PngDimensions -Path $Out
    if ($dim) { $last = $dim }

    if ($dim -and $dim.W -eq $expectedW -and $dim.H -gt 400) {
        Write-Output ("OK {0} bytes {1}x{2} -> {3}" -f $dim.Bytes, $dim.W, $dim.H, $Out)
        if (Test-Path -LiteralPath $profileDir) {
            Remove-Item -LiteralPath $profileDir -Recurse -Force -ErrorAction SilentlyContinue
        }
        exit 0
    }

    Write-Warning "第 $attempt 次截图尺寸异常（$(if ($dim) { "$($dim.W)x$($dim.H)" } else { '无文件' })），重试..."
    if (Test-Path -LiteralPath $profileDir) {
        Remove-Item -LiteralPath $profileDir -Recurse -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds 1
}

Write-Error "截图失败或尺寸持续异常（最后：$(if ($last) { "$($last.W)x$($last.H)" } else { '无文件' })）。可改用浏览器打开 HTML 后整页截图/打印 PDF。"
exit 3
