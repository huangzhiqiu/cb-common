<#
.SYNOPSIS
    Home Repo 第一步：只读盘点指定根目录下的 Git 仓库，生成 Other Repos 指针草稿所需信息。

.DESCRIPTION
    - 仅执行 git 只读查询（remote / 当前分支 / 最近提交 / 可选工作区状态），不修改任何文件或 Git 状态。
    - 遇到含 .git（目录或文件）的目录即认定为一个仓库并停止向下递归，
      因此不会列出“外层仓库内部的嵌套第三方克隆”。若要盘点某个具体父目录下的克隆，
      直接把该父目录作为 -Roots。
    - 跳过常见依赖/构建目录，避免进入 node_modules、target 等海量小目录。
    - 兼容 Windows PowerShell 5.1 与 PowerShell 7+；含中文输出，请以 UTF-8 BOM 保存。

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\inventory-repos.ps1 -Roots C:\Users\you\Desktop

.EXAMPLE
    .\inventory-repos.ps1 -Roots C:\Users\you\Desktop -IncludeDirty `
        -OutMarkdown .\仓库盘点.md -OutCsv .\仓库盘点.csv
#>

[CmdletBinding()]
param(
    [string[]]$Roots = @("$env:USERPROFILE\Desktop"),
    [int]$MaxDepth = 4,
    [switch]$IncludeDirty,
    [string]$OutMarkdown,
    [string]$OutCsv
)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# 这些目录不递归进入（依赖、构建产物、IDE 元数据等）
$script:SkipDirs = @(
    'node_modules', '.gradle', 'target', 'build', 'dist', 'out', '.idea',
    '.m2', 'packages', 'vendor', '.venv', 'venv', '__pycache__',
    '.pnpm-store', '.cache', '.git'
)

function Get-GitValue {
    param(
        [Parameter(Mandatory = $true)][string]$RepoPath,
        [Parameter(Mandatory = $true)][string[]]$GitArgs
    )
    $prev = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'SilentlyContinue'
        $out = & git -C $RepoPath @GitArgs 2>$null
        if ($LASTEXITCODE -eq 0) {
            return (($out | Out-String).Trim())
        }
    }
    catch { }
    finally { $ErrorActionPreference = $prev }
    return $null
}

function ConvertTo-MdCell {
    param([string]$Text)
    if ($null -eq $Text) { return '' }
    return (($Text -replace "`r?`n", ' ') -replace '\|', '\|').Trim()
}

$results = New-Object System.Collections.Generic.List[object]

foreach ($root in $Roots) {
    if ([string]::IsNullOrWhiteSpace($root)) { continue }
    if (-not (Test-Path -LiteralPath $root)) {
        Write-Warning "根目录不存在，已跳过：$root"
        continue
    }

    $resolvedRoot = (Resolve-Path -LiteralPath $root).Path
    $stack = New-Object System.Collections.Stack
    $stack.Push([pscustomobject]@{ Path = $resolvedRoot; Depth = 0 })

    while ($stack.Count -gt 0) {
        $cur = $stack.Pop()
        $repoPath = $cur.Path

        # 命中一个 Git 仓库（.git 目录或 worktree 的 .git 文件）：记录并剪枝
        if (Test-Path -LiteralPath (Join-Path $repoPath '.git')) {
            $origin = Get-GitValue -RepoPath $repoPath -GitArgs @('config', '--get', 'remote.origin.url')
            $branch = Get-GitValue -RepoPath $repoPath -GitArgs @('rev-parse', '--abbrev-ref', 'HEAD')
            $last   = Get-GitValue -RepoPath $repoPath -GitArgs @('log', '-1', '--date=short', '--format=%h %ad')

            $dirty = ''
            if ($IncludeDirty) {
                $porcelain = Get-GitValue -RepoPath $repoPath -GitArgs @('status', '--porcelain')
                if ([string]::IsNullOrWhiteSpace($porcelain)) { $dirty = 'clean' } else { $dirty = 'dirty' }
            }

            $results.Add([pscustomobject]@{
                Name        = Split-Path $repoPath -Leaf
                Path        = $repoPath
                Branch      = $branch
                LastCommit  = $last
                Dirty       = $dirty
                Remote      = $origin
            }) | Out-Null
            continue
        }

        if ($cur.Depth -ge $MaxDepth) { continue }

        $children = Get-ChildItem -LiteralPath $repoPath -Directory -Force -ErrorAction SilentlyContinue |
            Where-Object { $script:SkipDirs -notcontains $_.Name }

        foreach ($child in $children) {
            $stack.Push([pscustomobject]@{ Path = $child.FullName; Depth = ($cur.Depth + 1) })
        }
    }
}

$rows = $results | Sort-Object Path -Unique

Write-Host ("发现 {0} 个 Git 仓库（深度上限 {1}，剪枝嵌套克隆）：" -f $rows.Count, $MaxDepth) -ForegroundColor Cyan
$rows | Format-Table Name, Branch, LastCommit, Dirty, Path -AutoSize | Out-Host

if ($OutCsv) {
    $csvParent = Split-Path $OutCsv -Parent
    if ($csvParent -and -not (Test-Path -LiteralPath $csvParent)) {
        New-Item -ItemType Directory -Path $csvParent -Force | Out-Null
    }
    $rows | Export-Csv -LiteralPath $OutCsv -NoTypeInformation -Encoding UTF8
    Write-Host "已导出 CSV：$OutCsv" -ForegroundColor Green
}

if ($OutMarkdown) {
    $mdParent = Split-Path $OutMarkdown -Parent
    if ($mdParent -and -not (Test-Path -LiteralPath $mdParent)) {
        New-Item -ItemType Directory -Path $mdParent -Force | Out-Null
    }

    $sb = New-Object System.Text.StringBuilder
    [void]$sb.AppendLine('# 仓库盘点（inventory-repos.ps1 自动生成）')
    [void]$sb.AppendLine('')
    [void]$sb.AppendLine(("- 生成时间：{0:yyyy-MM-dd HH:mm:ss}" -f (Get-Date)))
    [void]$sb.AppendLine(("- 扫描根：{0}" -f (($Roots) -join '; ')))
    [void]$sb.AppendLine(("- 仓库数：{0}" -f $rows.Count))
    [void]$sb.AppendLine('')
    [void]$sb.AppendLine('| 名称 | 分支 | 最近提交 | 状态 | 本地路径 | Remote |')
    [void]$sb.AppendLine('|---|---|---|---|---|---|')
    foreach ($r in $rows) {
        [void]$sb.AppendLine(("| {0} | {1} | {2} | {3} | `{4}` | {5} |" -f `
            (ConvertTo-MdCell $r.Name),
            (ConvertTo-MdCell $r.Branch),
            (ConvertTo-MdCell $r.LastCommit),
            (ConvertTo-MdCell $r.Dirty),
            (ConvertTo-MdCell $r.Path),
            (ConvertTo-MdCell $r.Remote)))
    }
    [System.IO.File]::WriteAllText($OutMarkdown, $sb.ToString(), (New-Object System.Text.UTF8Encoding($true)))
    Write-Host "已导出 Markdown：$OutMarkdown" -ForegroundColor Green
}

if (-not $OutCsv -and -not $OutMarkdown) {
    Write-Host "提示：加 -OutMarkdown 或 -OutCsv 可保存结果；加 -IncludeDirty 可查看工作区是否脏。" -ForegroundColor DarkGray
}
