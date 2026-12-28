# 批量浅克隆 OpenAPI 参考仓库（Windows PowerShell 7）
#
# 默认只克隆推荐的 Top 5（与 Java/Spring Boot 落地最相关）：
#   ./clone-openapi-repos.ps1
#
# 克隆资料清单中的全部 17 个：
#   ./clone-openapi-repos.ps1 -All
#
# 只克隆指定仓库（逗号分隔）：
#   ./clone-openapi-repos.ps1 -Repos xiaoymin/knife4j,stoplightio/spectral
#
# 已完整克隆的目录自动跳过；下载中断的残缺目录（只有 .git、无工作区文件）会删除重拉。
# 单个仓库超过 10 分钟判定 TIMEOUT；结果写入 clone-result.csv，日志在 clone-logs/。

param(
    [switch]$All,
    [string[]]$Repos
)

$ErrorActionPreference = 'Continue'
$env:GIT_TERMINAL_PROMPT = '0'

$base     = Split-Path -Parent $MyInvocation.MyCommand.Path
$reposDir = Join-Path $base 'repos'
$logDir   = Join-Path $base 'clone-logs'
New-Item -ItemType Directory -Force -Path $reposDir, $logDir | Out-Null

# 推荐 Top 5：按“对 Java/Spring Boot 开发者的落地与最佳实践参考价值”排序
$topRepos = @(
    'springdoc/springdoc-openapi-demos',   # 1 Boot4 官方示例（WebMVC/WebFlux/Scalar/HATEOAS/Gateway/MCP）
    'OAI/OpenAPI-Specification',           # 2 规范源文 + 官方示例
    'springdoc/springdoc-openapi',         # 3 springdoc 库源码与集成测试
    'stripe/openapi',                      # 4 生产级真实契约（统一模型/错误/幂等/SDK 变体）
    'APIs-guru/openapi-directory'          # 5 数千个真实厂商契约聚合，横向对比
)

# 其余 12 个：介绍见 README.md“待克隆清单”，需要时用 -All 或 -Repos 拉取
$otherRepos = @(
    'APIs-guru/awesome-openapi3',
    'xiaoymin/knife4j',
    'OpenAPITools/openapi-generator',
    'github/rest-api-description',
    'swagger-api/swagger-ui',
    'stoplightio/spectral',
    'stoplightio/prism',
    'schemathesis/schemathesis',
    'oasdiff/oasdiff',
    'OpenAPITools/openapi-diff',
    'daveshanley/vacuum',
    'microsoft/kiota'
)

if ($Repos -and $Repos.Count -gt 0) {
    $list = $Repos
} elseif ($All) {
    $list = $topRepos + $otherRepos
} else {
    $list = $topRepos
}

Write-Host ("本次计划克隆 {0} 个仓库（模式：{1}）" -f $list.Count, $(if ($All) {'ALL'} elseif ($Repos) {'CUSTOM'} else {'TOP5'})) -ForegroundColor Cyan

$results = foreach ($slug in $list) {
    $name   = $slug.Split('/')[-1]
    $target = Join-Path $reposDir $name
    $outLog = Join-Path $logDir "$name.log"
    $errLog = Join-Path $logDir "$name.err.log"
    $start  = Get-Date

    # 完整克隆判定：.git/HEAD 存在、git 可识别、工作区有实际文件
    $valid = $false
    if (Test-Path (Join-Path $target '.git/HEAD')) {
        $inside = & git -C $target rev-parse --is-inside-work-tree 2>$null
        $fileCount = (Get-ChildItem $target -Recurse -File -ErrorAction SilentlyContinue |
                      Where-Object { $_.FullName -notlike '*\.git\*' } | Measure-Object).Count
        if ($LASTEXITCODE -eq 0 -and "$inside" -eq 'true' -and $fileCount -gt 0) { $valid = $true }
    }

    if ($valid) {
        $size = [math]::Round(((Get-ChildItem $target -Recurse -File -ErrorAction SilentlyContinue |
                    Measure-Object Length -Sum).Sum / 1MB), 1)
        Write-Host "[SKIP] $name (already cloned, ${size} MB)" -ForegroundColor DarkGray
        [pscustomobject]@{ repo = $slug; name = $name; status = 'EXISTS'; seconds = 0; sizeMB = $size }
        continue
    }

    if (Test-Path $target) { Remove-Item $target -Recurse -Force -ErrorAction SilentlyContinue }

    $url = "https://github.com/$slug.git"
    Write-Host ("[{0}] CLONE {1}" -f (Get-Date -Format 'HH:mm:ss'), $slug) -ForegroundColor Cyan

    # 低速保护：30s 内下载速度低于 1KB/s 即让 git 自行失败，避免连接挂起长时间占用；
    # 外层再给 240s 硬超时。失败/中断的目录下次运行会清理重拉。
    $p = Start-Process -FilePath 'git' `
        -ArgumentList @('-c', 'http.lowSpeedLimit=1000', '-c', 'http.lowSpeedTime=30', `
                        'clone', '--depth', '1', '--single-branch', $url, $target) `
        -NoNewWindow -PassThru -RedirectStandardOutput $outLog -RedirectStandardError $errLog

    $status = 'OK'
    if (-not $p.WaitForExit(240000)) {
        try { $p.Kill() } catch {}
        $status = 'TIMEOUT'
    } elseif ($p.ExitCode -ne 0) {
        $status = "FAIL($($p.ExitCode))"
    }

    $sec  = [math]::Round(((Get-Date) - $start).TotalSeconds, 1)
    $size = ''
    if (Test-Path $target) {
        $size = [math]::Round(((Get-ChildItem $target -Recurse -File -ErrorAction SilentlyContinue |
                    Measure-Object Length -Sum).Sum / 1MB), 1)
    }
    $color = if ($status -eq 'OK') { 'Green' } elseif ($status -like 'FAIL*' -or $status -eq 'TIMEOUT') { 'Red' } else { 'Yellow' }
    Write-Host ("    -> {0}  {1}s  {2} MB" -f $status, $sec, $size) -ForegroundColor $color

    [pscustomobject]@{ repo = $slug; name = $name; status = $status; seconds = $sec; sizeMB = $size }
}

$csv = Join-Path $base 'clone-result.csv'
$results | Export-Csv -Path $csv -NoTypeInformation -Encoding UTF8

Write-Host ''
Write-Host '===== 克隆汇总 =====' -ForegroundColor Cyan
$results | Format-Table name, status, seconds, sizeMB -AutoSize
$ok = ($results | Where-Object { $_.status -in @('OK', 'EXISTS') }).Count
Write-Host "成功/已存在: $ok / $($list.Count)；结果已写入 $csv" -ForegroundColor Green
