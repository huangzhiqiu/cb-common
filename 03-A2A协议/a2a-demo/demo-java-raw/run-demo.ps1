# 一键编译并运行零依赖 A2A Demo（Windows PowerShell 7）
# 用法：在本目录执行  pwsh -File .\run-demo.ps1
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$out = Join-Path $root 'out'
if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory -Force -Path $out | Out-Null

Write-Host '[1/4] 编译 Java 源码 ...' -ForegroundColor Cyan
$src = Get-ChildItem -Recurse -Path (Join-Path $root 'src') -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d $out $src
if ($LASTEXITCODE -ne 0) { throw '编译失败，请确认已安装 JDK 17+（本机为 JDK21）。' }

$port = 8080
# 让 JVM 标准输出/错误统一用 UTF-8，避免中文在 Windows 重定向时乱码
$env:JAVA_TOOL_OPTIONS = '-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8'
$serverLog = Join-Path $root 'server.out.log'
$serverErr = Join-Path $root 'server.err.log'
$clientLog = Join-Path $root 'client.out.log'

Write-Host "[2/4] 后台启动 A2A 服务端（端口 $port）..." -ForegroundColor Cyan
$server = Start-Process -FilePath 'java' `
    -ArgumentList @('-cp', $out, 'a2a.demo.A2aServer', "$port") `
    -PassThru -RedirectStandardOutput $serverLog -RedirectStandardError $serverErr -WindowStyle Hidden

try {
    $ready = $false
    for ($i = 0; $i -lt 40; $i++) {
        try {
            Invoke-WebRequest "http://127.0.0.1:$port/.well-known/agent-card.json" -UseBasicParsing -TimeoutSec 2 | Out-Null
            $ready = $true; break
        } catch { Start-Sleep -Milliseconds 500 }
    }
    if (-not $ready) {
        Write-Host '服务端启动失败，错误日志：' -ForegroundColor Red
        if (Test-Path $serverErr) { Get-Content $serverErr -Encoding UTF8 }
        throw '服务端未在预期时间内就绪。'
    }

    Write-Host '[3/4] 运行 A2A 客户端 ...' -ForegroundColor Cyan
    & java -cp $out a2a.demo.A2aClient "http://127.0.0.1:$port" 2>&1 |
        Tee-Object -FilePath $clientLog

    Write-Host '[4/4] 完成，日志已保存：client.out.log / server.out.log' -ForegroundColor Green
}
finally {
    if ($server -and -not $server.HasExited) {
        Stop-Process -Id $server.Id -Force -ErrorAction SilentlyContinue
        Write-Host '已停止后台服务端。' -ForegroundColor DarkGray
    }
    Remove-Item Env:\JAVA_TOOL_OPTIONS -ErrorAction SilentlyContinue
}
