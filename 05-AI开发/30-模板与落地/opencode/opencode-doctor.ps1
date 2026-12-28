<#
.SYNOPSIS
    OpenCode 本机只读体检脚本（V1 / V2 自适应），配合《learnopencode 教程导读与版本适配.md》使用。

.DESCRIPTION
    只做“探测 + 校验 + 建议”，不会修改任何配置/数据库，不会执行升级，默认不联网。
    检查内容：
      1) opencode 命令来源、版本（识别 V1/V2）、是否存在多个 opencode（PATH 冲突）与安装渠道；
      2) 全局配置目录、会话数据库 opencode.db 体积与备份情况（只提示备份命令，不代执行）；
      3) 在指定项目目录运行 `opencode debug config` 校验项目配置（V1/V2 字段错配会明确提示换模板）；
      4) 检查本参考库 V1/V2 模板、/commit 命令、导读、同步脚本是否在位；
      5) 给出 scoop/npm/官方脚本升级要点与升级后自检命令（仅打印，不执行）。
    -Deep  : 额外执行只读的 list/status/models 自检（V2 跑全套；V1 仅跑确定可用的 models）。
             每个子命令用后台作业 + 25 秒超时保护，避免挂起；可能需要登录/联网。
    -Strict: 存在 ERROR 时以退出码 1 结束（默认始终 exit 0，仅输出报告，方便日常双击/CI 观察）。

.EXAMPLE
    # 在任意目录体检当前项目（默认项目根=当前目录）
    powershell -NoProfile -ExecutionPolicy Bypass -File .\opencode-doctor.ps1

.EXAMPLE
    # 指定 Java 项目根，并执行深度只读自检
    powershell -NoProfile -ExecutionPolicy Bypass -File .\opencode-doctor.ps1 -ProjectRoot D:\code\my-app -Deep

.NOTES
    兼容系统自带 Windows PowerShell 5.1（未使用 PS7 专属语法）；建议以 UTF-8 BOM 保存。
    作者：AI开发参考库  日期：2026-12-25
#>
[CmdletBinding()]
param(
    [string]$ProjectRoot = (Get-Location).Path,
    [switch]$Deep,
    [switch]$Strict
)

# ---------- 编码与全局状态 ----------
try {
    # 切到 UTF-8 代码页，兼顾真实控制台中文显示与输出捕获
    cmd /c "chcp 65001 >nul 2>&1"
    [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)
    $OutputEncoding = [Console]::OutputEncoding
} catch { }

$script:ErrCount  = 0
$script:WarnCount = 0
$script:InfoCount = 0

function Write-Title {
    param([string]$Text)
    Write-Host ""
    Write-Host ("=" * 78) -ForegroundColor DarkCyan
    Write-Host $Text -ForegroundColor Cyan
    Write-Host ("=" * 78) -ForegroundColor DarkCyan
}
function Write-Ok {
    param([string]$Text)
    $script:InfoCount++
    Write-Host "[ OK ] $Text" -ForegroundColor Green
}
function Write-Note {
    param([string]$Text)
    $script:InfoCount++
    Write-Host "[INFO] $Text" -ForegroundColor Gray
}
function Write-Warn2 {
    param([string]$Text)
    $script:WarnCount++
    Write-Host "[WARN] $Text" -ForegroundColor Yellow
}
function Write-Err2 {
    param([string]$Text)
    $script:ErrCount++
    Write-Host "[FAIL] $Text" -ForegroundColor Red
}

# 带超时地运行 opencode 只读子命令（仅 -Deep 使用），PS5.1 兼容
function Invoke-OcTimed {
    param(
        [Parameter(Mandatory = $true)][string[]]$OcArgs,
        [int]$TimeoutSec = 25,
        [int]$MaxLines = 40
    )
    $job = Start-Job -ScriptBlock {
        param([string[]]$a)
        $ErrorActionPreference = 'Continue'
        & opencode @a 2>&1 | ForEach-Object { $_.ToString() }
    } -ArgumentList (, $OcArgs)

    $lines = @()
    if (Wait-Job -Job $job -Timeout $TimeoutSec) {
        $received = Receive-Job -Job $job -ErrorAction SilentlyContinue
        if ($received) { $lines = @($received | ForEach-Object { $_.ToString() }) }
    } else {
        Stop-Job -Job $job -ErrorAction SilentlyContinue
        $lines = @("（子命令 $($OcArgs -join ' ') 超过 ${TimeoutSec}s 未返回，已跳过；可在终端手动运行）")
    }
    Remove-Job -Job $job -Force -ErrorAction SilentlyContinue

    if ($lines.Count -gt $MaxLines) {
        $lines = @($lines | Select-Object -First $MaxLines)
        $lines += "……（输出较长，仅显示前 $MaxLines 行）"
    }
    return ($lines -join [Environment]::NewLine)
}

# ================= 0. 头部 =================
Write-Title "OpenCode 只读体检  ·  $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Note "项目根 ProjectRoot = $ProjectRoot"
Write-Note "脚本位置 PSScriptRoot = $PSScriptRoot"
if ($Deep) { Write-Note "已启用 -Deep：将执行只读 list/status/models 自检（含超时保护，可能需要登录/联网）" }
else       { Write-Note "默认快速模式：不执行 list/status/models；加 -Deep 可做升级后自检" }

if (-not (Test-Path -LiteralPath $ProjectRoot)) {
    Write-Err2 "ProjectRoot 不存在：$ProjectRoot"
    Write-Host ""
    Write-Host "请用 -ProjectRoot 指定真实存在的项目目录后重试。" -ForegroundColor Red
    if ($Strict) { exit 1 } else { exit 0 }
}

# ================= 1. 命令来源 / 版本 / 渠道 =================
Write-Title "1. opencode 命令、版本与安装渠道"

$cmds = @(Get-Command opencode -All -ErrorAction SilentlyContinue)
if ($cmds.Count -eq 0) {
    Write-Err2 "PATH 中找不到 opencode 命令。请确认已安装，或用绝对路径调用。"
    Write-Note "本机历史安装方式为 scoop：scoop bucket add extras; scoop install extras/opencode（社区源，版本可能滞后）"
    Write-Note "也可使用官方 V2 脚本（Git Bash）：curl -fsSL https://opencode.ai/v2/install | bash"
    Write-Host ""
    Write-Host "体检在第 1 步终止（未发现 opencode）。本脚本未修改任何内容。" -ForegroundColor Yellow
    if ($Strict) { exit 1 } else { exit 0 }
}

$sources = @($cmds | ForEach-Object { $_.Source } | Where-Object { $_ })
foreach ($s in $sources) { Write-Ok "发现 opencode：$s" }
if ($sources.Count -gt 1) {
    Write-Warn2 "存在多个 opencode 来源，PATH 顺序决定实际生效版本，可能导致升级后仍显示旧版："
    $i = 0
    foreach ($s in $sources) { $i++; Write-Host ("         #{0}  {1}" -f $i, $s) -ForegroundColor Yellow }
    Write-Note "用 Get-Command opencode -All 复查；卸载多余安装（scoop uninstall opencode / npm uninstall -g @opencode/cli）或调整 PATH 顺序。"
} else {
    Write-Ok "PATH 中仅有一个 opencode 来源（无多版本 PATH 冲突）。"
}

$versionRaw = ""
$major = 0
try {
    $versionRaw = (& opencode --version 2>&1 | Out-String).Trim()
} catch {
    Write-Err2 "执行 opencode --version 失败：$($_.Exception.Message)"
}
if ($versionRaw) {
    Write-Ok "opencode --version = $versionRaw"
    if ($versionRaw -match '(\d+)\.(\d+)\.(\d+)') {
        $major = [int]$Matches[1]
        if ($major -ge 2) {
            Write-Ok "主版本 V$major：按 OpenCode V2 处理（复数 permissions/agents、mcp.servers、compaction.keep 等）。"
        } elseif ($major -eq 1) {
            Write-Warn2 "主版本 V1（$versionRaw）：只能使用 V1 单数配置键（permission/agent/mcp.<name>）；V2 原生配置会校验失败。"
        } else {
            Write-Warn2 "无法识别的主版本号：$versionRaw，请以 opencode --version 与官方迁移文档为准。"
        }
    }
}

# 安装渠道推断（基于路径，仅提示）
$primary = ($sources | Select-Object -First 1)
if ($primary) {
    $p = $primary.ToLowerInvariant()
    if ($p -match 'scoop') {
        Write-Note "安装渠道识别为 Scoop（路径含 scoop）。注意：extras/opencode 为社区维护源，可能停留在 1.x；且 scoop/choco 不支持 opencode upgrade --major 自动迁移，需手动升级。"
    } elseif ($p -match '\.opencode[\\/]bin') {
        Write-Note "安装渠道识别为官方脚本（~/.opencode/bin）。升级通常重跑官方 v2 安装脚本；注意与 scoop/npm 版本的 PATH 优先级。"
    } elseif ($p -match 'npm|node_modules|nvm|fnm|volta') {
        Write-Note "安装渠道识别为 Node 包管理器。V1 包名 opencode-ai，V2 包名 @opencode/cli；切换大版本注意卸载旧包。"
    } else {
        Write-Note "未能从路径识别安装渠道：$primary"
    }
}

# ================= 2. 全局配置 / 数据 / 备份 =================
Write-Title "2. 全局配置、会话数据库与备份"

$cfgDir = Join-Path $env:USERPROFILE '.config\opencode'
if (Test-Path -LiteralPath $cfgDir) {
    Write-Ok "全局配置目录存在：$cfgDir"
    foreach ($f in @('opencode.jsonc', 'opencode.json', 'AGENTS.md', 'package.json', 'cli.json', 'tui.json')) {
        $fp = Join-Path $cfgDir $f
        if (Test-Path -LiteralPath $fp) {
            $fi = Get-Item -LiteralPath $fp -Force
            Write-Note ("  - {0}  ({1:N1} KB, 修改于 {2:yyyy-MM-dd})" -f $f, ($fi.Length/1KB), $fi.LastWriteTime)
        }
    }
} else {
    Write-Warn2 "全局配置目录不存在：$cfgDir（首次运行 opencode 后通常会生成）。"
}

$dataDb = Join-Path $env:USERPROFILE '.local\share\opencode\opencode.db'
if (Test-Path -LiteralPath $dataDb) {
    $db = Get-Item -LiteralPath $dataDb -Force
    $sizeMB = $db.Length / 1MB
    Write-Ok ("会话数据库存在：{0}（{1:N1} MB，修改于 {2:yyyy-MM-dd HH:mm}）" -f $dataDb, $sizeMB, $db.LastWriteTime)
    $bak = @(Get-ChildItem -LiteralPath (Split-Path $dataDb -Parent) -Filter 'opencode.db.bak-*' -Force -ErrorAction SilentlyContinue)
    if ($bak.Count -gt 0) {
        Write-Ok "发现 $($bak.Count) 个 opencode.db 备份（最近：$($bak | Sort-Object LastWriteTime -Descending | Select-Object -First 1 -ExpandProperty Name)）。"
    } else {
        Write-Warn2 "未发现 opencode.db 备份。升级大版本前建议先备份（含 -wal/-shm），可执行："
        $ts = Get-Date -Format 'yyyyMMdd-HHmmss'
        Write-Host "      Copy-Item `"$dataDb*`" `"$dataDb.bak-$ts`" -Force" -ForegroundColor Yellow
        Write-Host "      Compress-Archive -Path `"$cfgDir\*`" -DestinationPath `"$cfgDir-config-$ts.zip`" -Force" -ForegroundColor Yellow
    }
} else {
    Write-Note "未发现默认位置的 opencode.db：$dataDb（若你自定义了数据目录，以 opencode debug paths 为准）。"
}

# debug paths（只读，V1 已验证可用）
Write-Note "opencode debug paths 输出："
try {
    $pathsOut = (& opencode debug paths 2>&1 | Out-String).Trim()
    if ($pathsOut) {
        foreach ($line in ($pathsOut -split "`r?`n" | Select-Object -First 20)) {
            if ($line.Trim()) { Write-Host "      $($line.Trim())" -ForegroundColor DarkGray }
        }
    }
} catch {
    Write-Warn2 "opencode debug paths 执行失败：$($_.Exception.Message)"
}

# ================= 3. 项目配置校验（核心） =================
Write-Title "3. 项目 opencode 配置校验（opencode debug config）"

$candidates = @(
    (Join-Path $ProjectRoot 'opencode.jsonc'),
    (Join-Path $ProjectRoot 'opencode.json'),
    (Join-Path $ProjectRoot '.opencode\opencode.jsonc'),
    (Join-Path $ProjectRoot '.opencode\opencode.json')
)
$projCfg = $null
foreach ($c in $candidates) {
    if (Test-Path -LiteralPath $c) { $projCfg = $c; break }
}

if (-not $projCfg) {
    Write-Note "项目根未发现 opencode.json(c) 或 .opencode\opencode.json(c)：$ProjectRoot"
    Write-Note "如需落地模板，可从本参考库复制（V1 用 opencode.jsonc，V2 用 opencode.v2.jsonc 改名）。"
} else {
    Write-Ok "使用项目配置：$projCfg"
    Push-Location -LiteralPath $ProjectRoot
    $cfgOutput = ""
    $cfgCode = 0
    try {
        $cfgOutput = (& opencode debug config 2>&1 | Out-String)
        $cfgCode = $LASTEXITCODE
    } catch {
        $cfgCode = 1
        $cfgOutput = $_.Exception.Message
    } finally {
        Pop-Location
    }

    if ($cfgCode -eq 0) {
        Write-Ok "opencode debug config 退出码 0：项目配置可被当前 opencode 正常解析。"
    } else {
        Write-Err2 "opencode debug config 退出码 $cfgCode：配置存在问题。关键输出如下："
        $interesting = $cfgOutput -split "`r?`n" |
            Where-Object { $_ -match 'invalid|not supported|error|unknown|expected|V1|V2|permission|agent|mcp|compaction' } |
            ForEach-Object { $_.Trim() } |
            Where-Object { $_ } |
            Select-Object -Unique -First 20
        if ($interesting) {
            foreach ($l in $interesting) { Write-Host "      $l" -ForegroundColor Red }
        } else {
            $tail = ($cfgOutput -split "`r?`n" | Where-Object { $_.Trim() } | Select-Object -Last 15)
            foreach ($l in $tail) { Write-Host "      $($l.Trim())" -ForegroundColor Red }
        }
        if ($cfgOutput -match 'V2 permissions are not supported by OpenCode V1') {
            Write-Warn2 "确诊：你在 V1 二进制上使用了 V2 原生 permissions 字段。请改用本库 V1 模板 opencode.jsonc（单数 permission/agent），或升级到 V2 后再用 opencode.v2.jsonc。"
        }
    }
}

$agentsMd = Join-Path $ProjectRoot 'AGENTS.md'
if (Test-Path -LiteralPath $agentsMd) {
    Write-Ok "项目根存在 AGENTS.md（AI 规则单一事实源）。"
} else {
    Write-Note "项目根暂无 AGENTS.md；可由 ..\AGENTS-java-springboot-template.md 复制并填实，再用 sync-ai-rules.ps1 同步给 Copilot/Junie/Cursor。"
}

# ================= 4. 参考库配套文件 =================
Write-Title "4. 本参考库配套文件检查（仅当脚本仍在参考库内时有效）"

$companions = @(
    @{ Name = 'V1 模板 opencode.jsonc（当前默认）'; Path = (Join-Path $PSScriptRoot 'opencode.jsonc') },
    @{ Name = 'V2 模板 opencode.v2.jsonc（升级后用）'; Path = (Join-Path $PSScriptRoot 'opencode.v2.jsonc') },
    @{ Name = '/commit 命令 command-commit.md'; Path = (Join-Path $PSScriptRoot 'command-commit.md') },
    @{ Name = '三工具同步脚本 sync-ai-rules.ps1'; Path = (Join-Path $PSScriptRoot '..\sync-ai-rules.ps1') },
    @{ Name = '教程导读与版本适配'; Path = (Join-Path $PSScriptRoot '..\..\02-opencode\learnopencode教程导读与版本适配.md') }
)
foreach ($item in $companions) {
    $full = $item.Path
    if ($full -and (Test-Path -LiteralPath $full)) {
        Write-Ok ("{0}：{1}" -f $item.Name, (Resolve-Path -LiteralPath $full).Path)
    } else {
        Write-Note ("未找到（脚本可能已被复制到参考库外，可忽略）：{0}" -f $item.Name)
    }
}

# ================= 5. 升级建议（仅打印） =================
Write-Title "5. 版本与升级建议（本脚本不会执行升级）"

if ($major -eq 1) {
    Write-Note "当前为 V1：继续使用同目录 opencode.jsonc（V1 写法，已在 1.19.3 实测 debug config 通过）。"
    Write-Note "V1 小版本补丁：scoop update opencode（不会跨大版本）。"
    Write-Warn2 "不要在 scoop 安装上直接依赖 opencode upgrade --major：迁移指南标注 scoop/choco 需手动迁移，且 extras 社区源可能仍停在 1.x。"
    Write-Note "若决定升 V2，务必先备份 opencode.db 与 .config\opencode，再在三条手动通道中三选一（scoop update 看源 / npm i -g @opencode/cli / 官方 v2 脚本），详见教程导读第 5 节。"
} elseif ($major -ge 2) {
    Write-Ok "当前为 V2：可使用同目录 opencode.v2.jsonc（复数 permissions/agents、mcp.servers、compaction.keep/buffer）。"
    Write-Note "升级后自检：opencode service status; opencode debug config; opencode debug paths log; opencode models; opencode plugin list; opencode mcp list; opencode session list。"
} else {
    Write-Note "未能确定主版本，请手动运行 opencode --version 并对照教程导读的版本矩阵。"
}

# ================= 6. 可选深度自检 =================
if ($Deep) {
    Write-Title "6. 深度只读自检（-Deep，每项 25s 超时）"
    if ($major -ge 2) {
        $deepCommands = @(
            @{ Label = 'service status'; Args = @('service', 'status') },
            @{ Label = 'plugin list';    Args = @('plugin', 'list') },
            @{ Label = 'mcp list';       Args = @('mcp', 'list') },
            @{ Label = 'session list';   Args = @('session', 'list') },
            @{ Label = 'models';         Args = @('models') }
        )
        foreach ($dc in $deepCommands) {
            Write-Host ""
            Write-Note ">>> opencode $($dc.Label)"
            $out = Invoke-OcTimed -OcArgs $dc.Args -TimeoutSec 25 -MaxLines 40
            if ($out) { Write-Host $out -ForegroundColor DarkGray }
        }
    } else {
        Write-Note "V1 下仅运行帮助中明确存在的 opencode models（其余 service/plugin/mcp/session 子动作以本机 opencode <cmd> --help 为准）："
        $out = Invoke-OcTimed -OcArgs @('models') -TimeoutSec 25 -MaxLines 40
        if ($out) { Write-Host $out -ForegroundColor DarkGray }
        Write-Note "V2 全套自检（service status / plugin list / mcp list / session list）请在升级 V2 后用 -Deep 运行。"
    }
}

# ================= 汇总 =================
Write-Title "体检汇总"
Write-Host ("  ERROR : {0}" -f $script:ErrCount)   -ForegroundColor $(if ($script:ErrCount) { 'Red' } else { 'Green' })
Write-Host ("  WARN  : {0}" -f $script:WarnCount)  -ForegroundColor $(if ($script:WarnCount) { 'Yellow' } else { 'Green' })
Write-Host ("  INFO  : {0}" -f $script:InfoCount)  -ForegroundColor Gray
Write-Host ""
Write-Note "本脚本为只读体检：未修改配置/数据库，未执行升级，未安装任何软件。"
Write-Note "完整版本适配、scoop 升级三通道与 IDEA/VSCode 集成见：02-opencode\learnopencode教程导读与版本适配.md"
Write-Host ""

if ($Strict -and $script:ErrCount -gt 0) { exit 1 }
exit 0
