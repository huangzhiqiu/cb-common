<#
.SYNOPSIS
    把 learn-opencode 教程 Markdown 中的 VitePress 站点根绝对图片路径
    （/images/...）改写为相对 docs/public/images 的路径，
    使在 GitHub 网页、VS Code / Typora 等本地 Markdown 预览中也能直接显示图片。

.DESCRIPTION
    背景：教程是 VitePress 站点，构建时 docs/public/* 会映射到站点根 /*，
    所以源码里统一写 /images/...。但直接在 GitHub 或本地打开 docs/<阶段>/*.md 时，
    根绝对路径会被解析到仓库根的 images/（实际在 docs/public/images/），导致裂图。

    本脚本只改写“属性值 / Markdown 链接”里以 /images/ 开头的前缀：
        src="/images/x"      -> src="../public/images/x"   （中文 docs/<阶段>/）
        data-zoom-src="/..." 同理
        ](/images/x)          -> ](../public/images/x)
    英文镜像 docs/en/<阶段>/ 会自动多一层 ../。
    不改动任何正文文字、不改动 http(s) 外链、不改动已经是相对路径的引用（幂等）。

    兼容 Windows PowerShell 5.1 与 PowerShell 7；文件以 UTF-8 无 BOM 写回。

.PARAMETER RepoRoot
    learn-opencode 克隆根目录。默认取脚本所在目录下的 learn-opencode。

.PARAMETER Apply
    真正写盘。不加时仅 dry-run 统计将修改的文件数与替换处数。

.PARAMETER Revert
    用 git checkout -- docs 还原本脚本对 docs 下 Markdown 的全部修改。
    为避免误删你自己的改动，需要同时加 -Force 才会执行。

.PARAMETER Force
    与 -Revert 配合，确认执行 git 还原。

.EXAMPLE
    # 先预演，不写文件
    powershell -ExecutionPolicy Bypass -File .\fix-learnopencode-image-paths.ps1

.EXAMPLE
    # 确认后执行
    powershell -ExecutionPolicy Bypass -File .\fix-learnopencode-image-paths.ps1 -Apply

.EXAMPLE
    # 一键还原（仅还原 docs 下 md；若你手动改过这些文件会一起被还原）
    powershell -ExecutionPolicy Bypass -File .\fix-learnopencode-image-paths.ps1 -Revert -Force
#>
[CmdletBinding()]
param(
    [string]$RepoRoot,
    [switch]$Apply,
    [switch]$Revert,
    [switch]$Force
)

$ErrorActionPreference = 'Stop'

# 注意：$PSScriptRoot 在 Windows PowerShell 5.1 的 param 默认值表达式中
# 可能尚未赋值（Join-Path 收到空字符串），因此默认目录放到脚本体里解析。
if ([string]::IsNullOrWhiteSpace($RepoRoot)) {
    $RepoRoot = Join-Path $PSScriptRoot 'learn-opencode'
}

if (-not (Test-Path -LiteralPath $RepoRoot)) {
    Write-Error "找不到教程仓库目录：$RepoRoot"
    exit 1
}

$docs = Join-Path $RepoRoot 'docs'
if (-not (Test-Path -LiteralPath $docs)) {
    Write-Error "找不到 docs 目录：$docs（请确认 RepoRoot 指向 learn-opencode 克隆根）"
    exit 1
}

# ---------- 还原模式 ----------
if ($Revert) {
    $git = Get-Command git -ErrorAction SilentlyContinue
    if (-not $git) {
        Write-Error '未找到 git，无法自动还原。可手动执行：git -C <RepoRoot> checkout -- docs'
        exit 1
    }
    if (-not $Force) {
        Write-Host '将执行（需加 -Force 确认）：' -ForegroundColor Yellow
        Write-Host "  git -C `"$RepoRoot`" checkout -- docs" -ForegroundColor Yellow
        Write-Host '注意：这会丢弃 docs 下所有未提交的 Markdown 修改（含本脚本的路径替换）。' -ForegroundColor Yellow
        exit 0
    }
    & git -C $RepoRoot checkout -- docs
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    Write-Host '已还原 docs 下 Markdown 的改动。' -ForegroundColor Green
    exit 0
}

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)

# 匹配属性值或 Markdown 链接中紧跟在 " ' ( 之后的 /images/ 前缀。
# 只匹配根绝对路径；已经是 ../public/images 的不会命中，因此可重复执行。
$pattern = '(?<=["''(])/images/'

$mdFiles = @(Get-ChildItem -LiteralPath $docs -Recurse -Filter '*.md' -File)
$changedFiles = 0
$totalHits = 0
$changedList = New-Object System.Collections.Generic.List[string]

foreach ($f in $mdFiles) {
    # 该 md 所在目录相对 docs 的层级：中文 <阶段> 为 1，英文 en/<阶段> 为 2。
    $relDir = $f.DirectoryName.Substring($docs.Length).TrimStart('\', '/')
    $depth = 0
    if ($relDir) { $depth = ($relDir -split '[\\/]').Count }
    $up = '../' * $depth
    $replacement = $up + 'public/images/'

    $text = [IO.File]::ReadAllText($f.FullName, [System.Text.Encoding]::UTF8)
    $hits = ([regex]::Matches($text, $pattern)).Count
    if ($hits -eq 0) { continue }

    $newText = [regex]::Replace($text, $pattern, $replacement)
    if ($newText -ne $text) {
        $changedFiles++
        $totalHits += $hits
        $changedList.Add($f.FullName)
        if ($Apply) {
            [IO.File]::WriteAllText($f.FullName, $newText, $utf8NoBom)
        }
    }
}

Write-Host ("扫描 Markdown：{0} 个；命中 /images/ 引用：{1} 处；涉及文件：{2} 个。" -f $mdFiles.Count, $totalHits, $changedFiles)

if (-not $Apply) {
    Write-Host '当前为 dry-run，未写盘。确认无误后追加 -Apply 执行。' -ForegroundColor Yellow
    exit 0
}

Write-Host '已写回（UTF-8 无 BOM）。' -ForegroundColor Green

# ---------- 写后校验：解析每个 md 中的相对图片是否真实存在 ----------
Write-Host ''
Write-Host '校验相对图片路径...' -ForegroundColor Cyan
$missing = New-Object System.Collections.Generic.List[string]
$checked = 0

foreach ($f in $mdFiles) {
    if (-not (Test-Path -LiteralPath $f.FullName)) { continue }
    $text = [IO.File]::ReadAllText($f.FullName, [System.Text.Encoding]::UTF8)

    $urls = New-Object System.Collections.Generic.List[string]
    foreach ($m in [regex]::Matches($text, '(?:src|data-src|data-zoom-src|href)\s*=\s*"([^"]+)"')) {
        $urls.Add($m.Groups[1].Value)
    }
    foreach ($m in [regex]::Matches($text, '!\[[^\]]*\]\(([^)]+)\)')) {
        $urls.Add($m.Groups[1].Value)
    }

    foreach ($u in $urls) {
        if (-not $u) { continue }
        if ($u -match '^(https?:|mailto:|#|data:)') { continue }
        # 去掉 query/hash
        $pathPart = ($u -split '[#?]', 2)[0]
        if (-not $pathPart) { continue }
        if ($pathPart -notmatch '\.(png|jpe?g|webp|gif|svg|avif|ico)$') { continue }

        $resolved = [IO.Path]::GetFullPath((Join-Path $f.DirectoryName ($pathPart -replace '/', '\')))
        $checked++
        if (-not (Test-Path -LiteralPath $resolved)) {
            $missing.Add(("{0} -> {1}" -f $f.Name, $pathPart))
        }
    }
}

Write-Host ("校验图片引用：{0} 个；仍缺失：{1} 个。" -f $checked, $missing.Count)
if ($missing.Count -gt 0) {
    Write-Host '以下图片在本地仍不存在（可能是上游仓库未收录的演示动图/附件）：' -ForegroundColor Yellow
    $missing | Select-Object -First 50 | ForEach-Object { Write-Host "  $_" -ForegroundColor Yellow }
} else {
    Write-Host '所有相对图片路径均能解析到本地文件。' -ForegroundColor Green
}

exit 0
