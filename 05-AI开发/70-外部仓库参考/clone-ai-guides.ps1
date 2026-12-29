# 70 区 AI Guide 批量浅克隆脚本（2026-12-29）
# 读取同目录 ai-guides-list.psv（| 分隔），action=clone 的仓库逐个 depth1 克隆，
# 已存在且有有效 HEAD 的跳过；存在 .git 但无有效提交（失败残留）的先删除再克隆；
# 每个最多重试 3 次；日志在 clone-logs/，汇总在 clone-summary-*.psv。
# 仅离线克隆，不执行仓库内脚本/hooks，不修改外层 git。
# 本机 GitHub 直连被重置，默认走本地 Clash 代理；如不需要传 -Proxy ''。
param(
    [string]$Proxy = 'http://127.0.0.1:7897'
)
$ErrorActionPreference = 'Continue'
$root = $PSScriptRoot
$list = Join-Path $root 'ai-guides-list.psv'
$logDir = Join-Path $root 'clone-logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$summary = Join-Path $logDir "clone-summary-$stamp.psv"
"id|dir|status|head|sizeMB|seconds|message" | Out-File -FilePath $summary -Encoding utf8

# git 全局代理参数（仅本脚本调用生效，不改 git config）
$gitProxy = @()
if ($Proxy) { $gitProxy = @('-c', "http.proxy=$Proxy", '-c', "https.proxy=$Proxy") }

$rows = Import-Csv -Delimiter '|' -Path $list
$total = ($rows | Where-Object { $_.action -eq 'clone' }).Count
$i = 0
foreach ($r in $rows) {
    if ($r.action -ne 'clone') {
        Write-Host ("[skip] {0} {1} (action={2})" -f $r.id, $r.dir, $r.action)
        Add-Content -Path $summary -Value ("{0}|{1}|skipped| | | |{2}" -f $r.id,$r.dir,$r.note)
        continue
    }
    $i++
    $dest = Join-Path $root $r.dir
    if (Test-Path (Join-Path $dest '.git')) {
        $head = git -C $dest rev-parse --short HEAD 2>$null
        if ($head) {
            Write-Host ("[exists] {0} {1} @{2}" -f $r.id,$r.dir,$head)
            Add-Content -Path $summary -Value ("{0}|{1}|exists|{2}| | |" -f $r.id,$r.dir,$head)
            continue
        } else {
            Write-Host ("[clean] invalid residual, removing: {0}" -f $r.dir)
            Remove-Item -LiteralPath $dest -Recurse -Force -ErrorAction SilentlyContinue
        }
    }
    Write-Host ("[{0}/{1}] cloning {2} ..." -f $i,$total,$r.dir)
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $ok = $false; $lastMsg = ''
    for ($attempt=1; $attempt -le 3 -and -not $ok; $attempt++) {
        $lf = Join-Path $logDir ("{0}-{1}.log" -f $r.id,$r.dir)
        git @gitProxy clone --depth 1 --progress $r.url $dest *>&1 |
            Tee-Object -FilePath $lf -Append | Out-Null
        if ($LASTEXITCODE -eq 0 -and (Test-Path (Join-Path $dest '.git'))) {
            $check = git -C $dest rev-parse --short HEAD 2>$null
            if ($check) { $ok = $true }
        }
        if (-not $ok) {
            $lastMsg = "attempt$attempt exit=$LASTEXITCODE"
            Write-Host ("  retry {0}: {1}" -f $attempt,$lastMsg)
            if (Test-Path $dest) { Remove-Item -LiteralPath $dest -Recurse -Force -ErrorAction SilentlyContinue }
            Start-Sleep -Seconds 5
        }
    }
    $sw.Stop()
    $head = ''; $sizeMB = 0
    if ($ok) {
        $head = git -C $dest rev-parse --short HEAD 2>$null
        $sizeMB = [math]::Round(((Get-ChildItem -LiteralPath $dest -Recurse -File -Force -ErrorAction SilentlyContinue |
            Measure-Object Length -Sum).Sum/1MB),1)
        Write-Host ("[ok] {0} @{1} {2}MB {3}s" -f $r.dir,$head,$sizeMB,[int]$sw.Elapsed.TotalSeconds)
        Add-Content -Path $summary -Value ("{0}|{1}|ok|{2}|{3}|{4}|" -f $r.id,$r.dir,$head,$sizeMB,[int]$sw.Elapsed.TotalSeconds)
    } else {
        Write-Host ("[FAIL] {0}: {1}" -f $r.dir,$lastMsg)
        Add-Content -Path $summary -Value ("{0}|{1}|FAIL| | |{2}|{3}" -f $r.id,$r.dir,[int]$sw.Elapsed.TotalSeconds,$lastMsg)
    }
}
Write-Host "=== DONE. summary: $summary ==="
