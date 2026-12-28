<#
.SYNOPSIS
    对项目根的 AGENTS.md 做轻量体检：占位符残留、Markdown 本地链接失效、
    代码/正文中疑似文件路径不存在、缺少构建测试章节。

.DESCRIPTION
    设计原则：
    - 只检查“能高置信判定”的问题，避免误伤 Java 泛型（如 List<String>）和命令参数。
    - Markdown 相对链接失效判为 ERROR（明确的引用）；占位符、疑似路径、缺章节判为 WARN。
    - 默认 WARN 不影响退出码；加 -Strict 时只要有 WARN 也返回 1（适合 CI）。
    - 跳过 ``` 代码块内部的占位符扫描（代码里的 <module> 常是命令示例）。
    - 兼容 Windows PowerShell 5.1 与 PowerShell 7+；脚本自身建议存为 UTF-8 BOM。

.PARAMETER ProjectRoot
    项目根目录，默认当前工作目录。脚本在该目录查找 AGENTS.md（也接受 AGENT.md）。

.PARAMETER AgentsFile
    直接指定要检查的 Markdown 文件（如模板文件）。指定后忽略 ProjectRoot 自动查找。

.PARAMETER Strict
    存在任意 WARN 时也以退出码 1 结束（CI 严格模式）。

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\check-agents.ps1
    powershell -NoProfile -ExecutionPolicy Bypass -File .\check-agents.ps1 -ProjectRoot D:\code\order-service -Strict
    powershell -NoProfile -ExecutionPolicy Bypass -File .\check-agents.ps1 -AgentsFile ..\templates\AGENTS.minimal.java.md
#>
[CmdletBinding()]
param(
    [string]$ProjectRoot = (Get-Location).Path,
    [string]$AgentsFile,
    [switch]$Strict
)

$ErrorActionPreference = 'Stop'
$script:errors = 0
$script:warnings = 0

function Write-Err([string]$msg) {
    $script:errors++
    Write-Host ("  [ERROR] " + $msg) -ForegroundColor Red
}
function Write-Warn2([string]$msg) {
    $script:warnings++
    Write-Host ("  [WARN]  " + $msg) -ForegroundColor Yellow
}
function Write-Ok([string]$msg) {
    Write-Host ("  [OK]    " + $msg) -ForegroundColor Green
}

# ---------- 定位文件 ----------
if ($AgentsFile) {
    if (-not (Test-Path -LiteralPath $AgentsFile -PathType Leaf)) {
        Write-Host "[FATAL] 指定的文件不存在：$AgentsFile" -ForegroundColor Red
        exit 2
    }
    $file = Get-Item -LiteralPath $AgentsFile
} else {
    if (-not (Test-Path -LiteralPath $ProjectRoot -PathType Container)) {
        Write-Host "[FATAL] 项目目录不存在：$ProjectRoot" -ForegroundColor Red
        exit 2
    }
    $candidates = @(
        (Join-Path $ProjectRoot 'AGENTS.md'),
        (Join-Path $ProjectRoot 'AGENT.md')
    )
    $file = $candidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
    if (-not $file) {
        Write-Host "[ERROR] 在 $ProjectRoot 下未找到 AGENTS.md（也没有 AGENT.md）。" -ForegroundColor Red
        exit 1
    }
}

$baseDir = $file.DirectoryName
$lines = [IO.File]::ReadAllLines($file.FullName, [System.Text.Encoding]::UTF8)
$fullText = ($lines -join "`n")

Write-Host "检查文件：$($file.FullName)" -ForegroundColor Cyan
Write-Host ("行数：{0}" -f $lines.Count)
Write-Host ''

# ---------- 1) 占位符残留（跳过代码块） ----------
Write-Host '[1/4] 未替换占位符'
$inFence = $false
$placeholderCount = 0
foreach ($raw in $lines) {
    if ($raw -match '^\s*```') { $inFence = -not $inFence; continue }
    if ($inFence) { continue }

    # 行内代码里的命名模式/命令/类型示例（如 should_<期望>_when_<条件>）不做占位符误报
    $scan = [regex]::Replace($raw, '`[^`]*`', ' ')
    foreach ($m in [regex]::Matches($scan, '<([^>\n]{1,40})>')) {
        $inner = $m.Groups[1].Value
        # 合法 Java 泛型/类型参数：无空格、无中文、无连字符/省略号/下划线，且像类型名或 K,V 组合
        $looksLikeType = ($inner -notmatch '[\s一-鿿\-_…]') -and ($inner -match '^[A-Za-z][A-Za-z0-9]*(?:\s*,\s*[A-Za-z][A-Za-z0-9]*)+$|^[A-Za-z][A-Za-z0-9]*$')
        if (-not $looksLikeType) {
            $placeholderCount++
            Write-Warn2 ("疑似未替换占位符：" + $m.Value)
        }
    }
}
if ($placeholderCount -eq 0) { Write-Ok '正文未发现说明性占位符（代码块内的命令示例不检查）。' }

# ---------- 2) Markdown 本地链接 ----------
Write-Host ''
Write-Host '[2/4] Markdown 本地链接'
$linkCount = 0
$linkedResolved = New-Object 'System.Collections.Generic.HashSet[string]'
foreach ($m in [regex]::Matches($fullText, '\[[^\]]*\]\(([^)]+)\)')) {
    $u = $m.Groups[1].Value.Trim()
    if (-not $u) { continue }
    if ($u -match '^(https?:|mailto:|tel:|#)') { continue }
    # 去掉 query / anchor
    $pathPart = ($u -split '[#?]', 2)[0]
    if (-not $pathPart) { continue }
    # 去掉可能的标题引号（如 ](path "title")）
    $pathPart = ($pathPart -split '\s+', 2)[0].Trim('"', "'")
    $linkCount++
    $resolved = [IO.Path]::GetFullPath((Join-Path $baseDir ($pathPart -replace '/', '\')))
    [void]$linkedResolved.Add($resolved.ToLowerInvariant())
    if (-not (Test-Path -LiteralPath $resolved)) {
        Write-Err ("本地链接目标不存在：$u")
    }
}
if ($script:errors -eq 0) { Write-Ok "检查了 $linkCount 个本地链接，未发现断链。" }

# ---------- 3) 代码/正文中疑似文件路径 ----------
Write-Host ''
Write-Host '[3/4] 疑似引用的本地文件/可执行'
$pathHits = 0
# 仅匹配“目录/文件名.扩展名”形态；无扩展名的 ./mvnw 属于命令，不在此检查，避免误报。
$pathPattern = '(?<![\w./-])((?:\.\.?/|[\w.\-]+/)+[\w.\-]+\.[A-Za-z0-9]{1,8})'
foreach ($m in [regex]::Matches($fullText, $pathPattern)) {
    $token = $m.Groups[1].Value.TrimEnd('.', ',', ';', ')', '"', "'")
    # 明显的命令参数/通配/变量跳过
    if ($token -match '[*{}<>=]' -or $token -match '^-') { continue }
    $resolved = [IO.Path]::GetFullPath((Join-Path $baseDir ($token -replace '/', '\')))
    if ($linkedResolved.Contains($resolved.ToLowerInvariant())) { continue }
    $pathHits++
    if (-not (Test-Path -LiteralPath $resolved)) {
        Write-Warn2 ("引用路径在当前工程不存在（若是待创建文件/命令参数可忽略）：$token")
    }
}
if ($pathHits -eq 0) { Write-Ok '未发现带扩展名的相对文件引用。' }

# ---------- 4) 必需章节（构建/测试） ----------
Write-Host ''
Write-Host '[4/4] 基础章节'
$hasBuild = $fullText -match '(构建|编译|build|compile|mvnw|gradle)'
$hasTest  = $fullText -match '(测试|验证|verify|test|JUnit)'
if ($hasBuild) { Write-Ok '包含构建/编译相关内容。' } else { Write-Warn2 '未发现构建/编译命令或说明。' }
if ($hasTest)  { Write-Ok '包含测试/验证相关内容。' } else { Write-Warn2 '未发现测试或验证要求。' }

# ---------- 汇总 ----------
Write-Host ''
Write-Host ('----------------------------------------')
Write-Host ("ERROR: {0}    WARN: {1}" -f $script:errors, $script:warnings)
if ($script:errors -gt 0) {
    Write-Host '结果：存在错误（断链/文件缺失），请先修复。' -ForegroundColor Red
    exit 1
}
if ($Strict -and $script:warnings -gt 0) {
    Write-Host '结果：-Strict 模式下存在 WARN，退出码 1。' -ForegroundColor Red
    exit 1
}
if ($script:warnings -gt 0) {
    Write-Host '结果：无阻断错误，但有警告，请人工确认（占位符/待建路径/缺章节）。' -ForegroundColor Yellow
    exit 0
}
Write-Host '结果：通过。' -ForegroundColor Green
exit 0
