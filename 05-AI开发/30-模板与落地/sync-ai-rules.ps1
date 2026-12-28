<#
.SYNOPSIS
    以项目根 AGENTS.md 为唯一事实源，同步生成各 AI 工具的规则入口文件。

.DESCRIPTION
    生成/更新：
      .github/copilot-instructions.md   GitHub Copilot（VS Code / JetBrains）稳定入口
      .junie/AGENTS.md                  JetBrains Junie 新规范位置（默认生成）
      .junie/guidelines.md              旧版 Junie 位置（仅加 -JunieLegacy 时额外生成）
      .cursor/rules/00-agents.mdc       Cursor 规则（-IncludeCursor 新建；若该文件已存在，
                                        则无论是否带开关都会自动纳入同步/校验，避免漏同步）
      CLAUDE.md                         不存在时创建为仅含 "@AGENTS.md" 的 import 文件（已存在则不覆盖）

    -Check 模式只比对不写入；存在缺失或漂移时以退出码 1 结束，可用于 CI / pre-commit。
    兼容 Windows PowerShell 5.1 与 PowerShell 7+。
    编码约定：脚本文件本身建议保存为 “UTF-8 带 BOM”（保证 PS5.1 正确解析其中中文）；
    所有“生成出来”的规则文件统一以 UTF-8 无 BOM 写入（对 Git / Copilot / Junie 更友好）。

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\sync-ai-rules.ps1 -ProjectRoot C:\code\my-java-app

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\sync-ai-rules.ps1 -ProjectRoot . -IncludeCursor -JunieLegacy

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\sync-ai-rules.ps1 -ProjectRoot . -Check
#>
#requires -Version 5.1
[CmdletBinding()]
param(
    [string]$ProjectRoot = (Get-Location).Path,
    [switch]$Check,
    [switch]$IncludeCursor,
    [switch]$JunieLegacy
)

$ErrorActionPreference = 'Stop'

if (-not (Test-Path -LiteralPath $ProjectRoot)) { throw "ProjectRoot 不存在: $ProjectRoot" }
$root = (Resolve-Path -LiteralPath $ProjectRoot).Path

$source = Join-Path $root 'AGENTS.md'
if (-not (Test-Path -LiteralPath $source)) {
    throw "未找到唯一事实源: $source 。请先把 30-模板与落地\AGENTS-java-springboot-template.md 复制为项目根 AGENTS.md。"
}

# 生成文件统一 UTF-8 无 BOM
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$srcText = [System.IO.File]::ReadAllText($source, [System.Text.Encoding]::UTF8)
$stamp = "<!-- AUTO-GENERATED from AGENTS.md by sync-ai-rules.ps1. 请勿直接编辑本文件；修改根目录 AGENTS.md 后重新运行脚本。 -->" + "`n`n"

function Get-TargetContent {
    param([string]$Kind)
    switch ($Kind) {
        'copy' { return ($stamp + $srcText) }
        'cursor' {
            $front = @"
---
description: 项目共享 AI 规则（由根 AGENTS.md 自动同步，请勿手改）
globs: **/*
alwaysApply: true
---

"@
            return ($front + $srcText)
        }
    }
}

$targets = New-Object System.Collections.Generic.List[object]
$targets.Add([pscustomobject]@{ Rel = '.github/copilot-instructions.md'; Kind = 'copy' }) | Out-Null
$targets.Add([pscustomobject]@{ Rel = '.junie/AGENTS.md';                Kind = 'copy' }) | Out-Null
$junieLegacyRel = '.junie/guidelines.md'
$junieLegacyFull = Join-Path $root ($junieLegacyRel -replace '/', '\')
$junieLegacyExists = Test-Path -LiteralPath $junieLegacyFull
if ($JunieLegacy -or $junieLegacyExists) {
    $targets.Add([pscustomobject]@{ Rel = $junieLegacyRel; Kind = 'copy' }) | Out-Null
    if (-not $JunieLegacy -and $junieLegacyExists) {
        Write-Host "[auto] 检测到已存在旧版 Junie 副本 .junie/guidelines.md，自动纳入本次同步/校验" -ForegroundColor DarkCyan
    }
}

# Cursor：显式开关用于“首次创建”；文件已存在时自动纳入，保证后续不带开关也不会漏更新/漏校验。
$cursorRel = '.cursor/rules/00-agents.mdc'
$cursorFull = Join-Path $root ($cursorRel -replace '/', '\')
$cursorExists = Test-Path -LiteralPath $cursorFull
if ($IncludeCursor -or $cursorExists) {
    $targets.Add([pscustomobject]@{ Rel = $cursorRel; Kind = 'cursor' }) | Out-Null
    if (-not $IncludeCursor -and $cursorExists) {
        $act = '同步'
        if ($Check) { $act = '校验' }
        Write-Host "[auto] 检测到已存在 Cursor 副本，自动纳入本次$act（在新项目创建请加 -IncludeCursor）" -ForegroundColor DarkCyan
    }
}
if ($JunieLegacy) {
    Write-Host "[info] 已启用 -JunieLegacy：额外生成旧版 .junie/guidelines.md" -ForegroundColor DarkCyan
}

$drift = 0
$created = 0
$updated = 0
$unchanged = 0

foreach ($t in $targets) {
    $full = Join-Path $root ($t.Rel -replace '/', '\')
    $expected = Get-TargetContent -Kind $t.Kind
    $exists = Test-Path -LiteralPath $full

    if ($Check) {
        if (-not $exists) {
            Write-Host "[MISSING] $($t.Rel) （运行不带 -Check 的脚本生成）" -ForegroundColor Yellow
            $drift++
            continue
        }
        $actual = [System.IO.File]::ReadAllText($full, [System.Text.Encoding]::UTF8)
        $same = (($actual -replace "`r`n", "`n") -eq ($expected -replace "`r`n", "`n"))
        if (-not $same) {
            Write-Host "[DRIFT]   $($t.Rel) 与 AGENTS.md 不一致，请重新同步" -ForegroundColor Red
            $drift++
        } else {
            Write-Host "[OK]      $($t.Rel)" -ForegroundColor Green
        }
        continue
    }

    $dir = Split-Path -Parent $full
    if (-not (Test-Path -LiteralPath $dir)) {
        New-Item -ItemType Directory -Force -Path $dir | Out-Null
    }

    if ($exists) {
        $old = [System.IO.File]::ReadAllText($full, [System.Text.Encoding]::UTF8)
        $same = (($old -replace "`r`n", "`n") -eq ($expected -replace "`r`n", "`n"))
        if ($same) {
            Write-Host "[unchanged] $($t.Rel)" -ForegroundColor DarkGray
            $unchanged++
            continue
        }
        [System.IO.File]::WriteAllText($full, $expected, $utf8NoBom)
        Write-Host "[updated]   $($t.Rel)" -ForegroundColor Cyan
        $updated++
    } else {
        [System.IO.File]::WriteAllText($full, $expected, $utf8NoBom)
        Write-Host "[created]   $($t.Rel)" -ForegroundColor Green
        $created++
    }
}

# CLAUDE.md：只做 import，不复制正文；已存在不覆盖
$claude = Join-Path $root 'CLAUDE.md'
$importLine = '@AGENTS.md'
if (-not (Test-Path -LiteralPath $claude)) {
    if ($Check) {
        Write-Host "[MISSING]   CLAUDE.md 不存在（可选；Claude Code 用户可创建并写入 '$importLine'；不计入漂移失败）" -ForegroundColor Yellow
    } else {
        $claudeContent = "# Claude Code / Claude Agent 入口（单一事实源为 AGENTS.md）`n`n$importLine`n"
        [System.IO.File]::WriteAllText($claude, $claudeContent, $utf8NoBom)
        Write-Host "[created]   CLAUDE.md (import @AGENTS.md)" -ForegroundColor Green
        $created++
    }
} else {
    $claudeText = [System.IO.File]::ReadAllText($claude, [System.Text.Encoding]::UTF8)
    if ($claudeText -notmatch [regex]::Escape($importLine)) {
        Write-Host "[WARN]      CLAUDE.md 已存在但未包含 '$importLine'；为避免覆盖，请手动在其中加入该导入行。" -ForegroundColor Yellow
    } else {
        Write-Host "[OK]        CLAUDE.md 已通过 import 引用 AGENTS.md" -ForegroundColor Green
    }
}

if ($Check -and $drift -gt 0) {
    Write-Host "`n校验失败：发现 $drift 处未同步/缺失。请运行 sync-ai-rules.ps1（不带 -Check）后提交。" -ForegroundColor Red
    exit 1
}
if ($Check) {
    Write-Host "`n校验通过：所有受管 AI 规则入口均与 AGENTS.md 一致。" -ForegroundColor Green
} else {
    Write-Host "`n同步完成：新建 $created，更新 $updated，未变化 $unchanged。" -ForegroundColor Green
}
