# 一键运行 Python 官方 SDK 版 Demo（Windows PowerShell 7）
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$env:PYTHONUTF8 = '1'
$env:PYTHONIOENCODING = 'utf-8'
$env:PYTHONUNBUFFERED = '1'

$port = 8081
$serverLog = Join-Path $root 'server.out.log'
$serverErr = Join-Path $root 'server.err.log'
$clientLog = Join-Path $root 'client.out.log'

Write-Host '[1/3] 启动 Python A2A 服务端（端口 8081）...' -ForegroundColor Cyan
$server = Start-Process -FilePath 'python' `
    -ArgumentList @('server.py') `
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
        throw '服务端未就绪。'
    }

    Write-Host '[2/3] 运行 Python SDK 客户端 ...' -ForegroundColor Cyan
    & python client.py "http://127.0.0.1:$port" 2>&1 | Tee-Object -FilePath $clientLog

    Write-Host '[3/3] 完成，日志：client.out.log / server.out.log' -ForegroundColor Green
}
finally {
    if ($server -and -not $server.HasExited) {
        Stop-Process -Id $server.Id -Force -ErrorAction SilentlyContinue
        Write-Host '已停止服务端。' -ForegroundColor DarkGray
    }
}
