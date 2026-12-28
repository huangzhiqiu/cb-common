<#
.SYNOPSIS
    为一个 AI Agent / 并行任务创建独立 Git worktree（Windows PowerShell 5.1+）。

.DESCRIPTION
    在当前 Git 仓库中：
      1. 校验是否处于 Git 仓库；
      2. 可选 fetch 基线分支（默认 origin/main）；
      3. 在主仓库同级目录创建 <仓库名>-<Name>，并新建分支 agent/<Name>；
      4. 可选复制本地环境文件（只复制，不读取/打印内容）；
      5. 可选 lock 该 worktree（防止 prune/误删）。

    本脚本不安装依赖、不启动服务、不执行删除或强制操作。
    清理请使用：git worktree remove <目录>（详见 README）。

.EXAMPLE
    .\New-AiWorktree.ps1 -Name auth
    基于 origin/main 创建 ..\your-app-auth 与分支 agent/auth。

.EXAMPLE
    .\New-AiWorktree.ps1 -Name billing -BaseBranch develop -EnvFile .env -Lock
    基于 origin/develop 创建，复制 .env，并锁定 worktree。
#>

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$Name,

    [string]$BaseBranch = 'main',

    [string]$Remote = 'origin',

    [switch]$SkipFetch,

    [string]$EnvFile,

    [switch]$Lock
)

$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch { }

function Stop-WithMessage {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor Red
    exit 1
}

# 1) 校验 Git 仓库
$top = (& git rev-parse --show-toplevel 2>$null)
if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($top)) {
    Stop-WithMessage '当前目录不是 Git 仓库（git rev-parse 失败）。请在仓库根或其子目录运行。'
}
$top = $top.Trim()
$repoName = Split-Path $top -Leaf
$parentDir = Split-Path $top -Parent
$worktreeDir = Join-Path $parentDir ("{0}-{1}" -f $repoName, $Name)
$branchName = "agent/$Name"

if (Test-Path -LiteralPath $worktreeDir) {
    Stop-WithMessage "目标目录已存在：$worktreeDir（如需复用，请先 git worktree list 确认）。"
}

# 2) 获取基线
$startPoint = $BaseBranch
if (-not $SkipFetch) {
    Write-Host "[1/5] git fetch $Remote $BaseBranch" -ForegroundColor Cyan
    & git fetch $Remote $BaseBranch
    if ($LASTEXITCODE -ne 0) {
        Stop-WithMessage "fetch 失败。若本地已有 $Remote/$BaseBranch，可加 -SkipFetch 后重试。"
    }
    $startPoint = "$Remote/$BaseBranch"
} else {
    Write-Host "[1/5] 已跳过 fetch，使用本地基线：$startPoint" -ForegroundColor Yellow
}

# 3) 创建 worktree 与分支
Write-Host "[2/5] git worktree add `"$worktreeDir`" -b $branchName $startPoint" -ForegroundColor Cyan
& git worktree add "$worktreeDir" -b $branchName $startPoint
if ($LASTEXITCODE -ne 0) {
    Stop-WithMessage "创建 worktree 失败（常见原因：分支 agent/$Name 已存在，或基线引用不存在）。"
}

# 4) 可选复制环境文件（仅复制，不输出内容）
if ($EnvFile) {
    $src = if ([System.IO.Path]::IsPathRooted($EnvFile)) { $EnvFile } else { Join-Path $top $EnvFile }
    if (Test-Path -LiteralPath $src) {
        $dst = Join-Path $worktreeDir (Split-Path $src -Leaf)
        Copy-Item -LiteralPath $src -Destination $dst -Force
        Write-Host "[3/5] 已复制环境文件：$(Split-Path $src -Leaf)（请自行核对其中的端口/数据库/密钥，勿提交）" -ForegroundColor Yellow
    } else {
        Write-Warning "指定的环境文件不存在，已跳过复制：$src"
    }
} else {
    Write-Host "[3/5] 未指定 -EnvFile。新 worktree 不含 .env/本地配置/构建产物，需要时请手动复制。" -ForegroundColor Yellow
}

# 5) 可选锁定
if ($Lock) {
    Write-Host "[4/5] git worktree lock `"$worktreeDir`" --reason `"agent $Name running`"" -ForegroundColor Cyan
    & git worktree lock "$worktreeDir" --reason "agent $Name running"
    if ($LASTEXITCODE -ne 0) { Write-Warning 'lock 失败，可稍后手动执行 git worktree lock。' }
} else {
    Write-Host "[4/5] 未锁定（需要防误删/prune 时加 -Lock）。" -ForegroundColor DarkGray
}

Write-Host "[5/5] 完成。" -ForegroundColor Green
Write-Host ""
Write-Host "工作目录 : $worktreeDir" -ForegroundColor Green
Write-Host "分支     : $branchName" -ForegroundColor Green
Write-Host ""
Write-Host "后续步骤（按项目选择）：" -ForegroundColor Cyan
Write-Host "  cd `"$worktreeDir`""
Write-Host "  # 若未用 -EnvFile：Copy-Item ..\$repoName\.env .env"
Write-Host "  # Maven 首次构建：.\mvnw.cmd -q -DskipTests compile"
Write-Host "  # 启动 Agent 时，把会话工作目录指向上面的工作目录"
Write-Host "  # 任务结束并合并后："
Write-Host "  git worktree unlock `"$worktreeDir`"   （若锁定）"
Write-Host "  git worktree remove `"$worktreeDir`""
Write-Host "  git branch -d $branchName"
Write-Host ""
Write-Host "提示：git worktree remove 不会保护 .env 等被 .gitignore 忽略的文件，删除前请先备份。" -ForegroundColor Yellow
