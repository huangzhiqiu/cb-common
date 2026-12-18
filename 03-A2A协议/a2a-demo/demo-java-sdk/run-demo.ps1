# 一键运行官方 Java SDK 版 Demo（Windows PowerShell 7）
# 流程：必要时 Maven 打包 -> 后台启动 Quarkus 服务(8082) -> 运行官方客户端 -> 停服务
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$demoRoot = Split-Path $root -Parent
$tools = Join-Path $demoRoot 'tools'
$mvn = Join-Path $tools 'apache-maven-3.9.9\bin\mvn.cmd'
$settings = Join-Path $tools 'settings.xml'
$port = 8082

# 中文 Windows 控制台/日志统一 UTF-8，避免乱码
$env:JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8'

$serverLog = Join-Path $root 'server.out.log'
$serverErr = Join-Path $root 'server.err.log'
$clientLog = Join-Path $root 'client.out.log'
$jar = Join-Path $root 'target\quarkus-app\quarkus-run.jar'

# [1/4] 首次运行先打包（依赖已在本地仓库时很快）
if (-not (Test-Path $jar)) {
    Write-Host '[1/4] 未发现 quarkus-run.jar，执行 Maven 打包（首次会下载依赖，请耐心等待）...' -ForegroundColor Cyan
    & $mvn -s $settings -DskipTests -B package
    if ($LASTEXITCODE -ne 0) { throw 'Maven 打包失败，请查看上方日志。' }
} else {
    Write-Host '[1/4] 已存在 quarkus-run.jar，跳过打包（如需重新构建请先 mvn clean package）。' -ForegroundColor DarkGray
}

# [2/4] 启动 Quarkus 服务端
Write-Host '[2/4] 启动 Quarkus A2A 服务端（端口 8082）...' -ForegroundColor Cyan
$server = Start-Process -FilePath 'java' `
    -ArgumentList @('-jar', $jar) `
    -PassThru -RedirectStandardOutput $serverLog -RedirectStandardError $serverErr -WindowStyle Hidden

try {
    $ready = $false
    for ($i = 0; $i -lt 90; $i++) {
        try {
            Invoke-WebRequest "http://127.0.0.1:$port/.well-known/agent-card.json" `
                -UseBasicParsing -TimeoutSec 2 | Out-Null
            $ready = $true
            break
        } catch { Start-Sleep -Milliseconds 500 }
    }
    if (-not $ready) {
        Write-Host '服务端启动失败，错误日志（server.err.log）：' -ForegroundColor Red
        if (Test-Path $serverErr) { Get-Content $serverErr -Encoding UTF8 -Tail 80 }
        throw '服务端未在 45s 内就绪。'
    }
    Write-Host '服务端已就绪。' -ForegroundColor Green

    # [3/4] 运行官方 Java 客户端
    Write-Host '[3/4] 运行官方 Java SDK 客户端 ...' -ForegroundColor Cyan
    & $mvn -s $settings -q exec:java `
        "-Dexec.mainClass=a2a.demo.sdk.ClientMain" `
        "-Dexec.args=http://127.0.0.1:$port" 2>&1 | Tee-Object -FilePath $clientLog

    if ($LASTEXITCODE -ne 0) { throw '客户端执行失败。' }
    Write-Host '[4/4] 完成，客户端输出已保存 client.out.log' -ForegroundColor Green
}
finally {
    if ($server -and -not $server.HasExited) {
        Stop-Process -Id $server.Id -Force -ErrorAction SilentlyContinue
        Write-Host '已停止 Quarkus 服务端。' -ForegroundColor DarkGray
    }
}
