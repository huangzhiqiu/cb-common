# 一键启动 OpenAPI Demo（Windows PowerShell 7）
# 用法：在本目录执行  ./run-demo.ps1
# 启动后浏览器打开 http://localhost:8081/swagger-ui.html
# 停止：在当前终端按 Ctrl+C
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

# 中文控制台 UTF-8，避免日志乱码
$env:JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8'

# 选择 Maven：优先 PATH 中的 mvn；否则复用 03-A2A协议 目录内置的 Maven 3.9.9
$mvn = 'mvn'
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvnCmd) {
    $fallbackMvn = Join-Path $root '..\..\03-A2A协议\a2a-demo\tools\apache-maven-3.9.9\bin\mvn.cmd'
    if (Test-Path $fallbackMvn) {
        $mvn = (Resolve-Path $fallbackMvn).Path
        Write-Host "使用内置 Maven: $mvn" -ForegroundColor DarkGray
    } else {
        throw '未找到 mvn，且不存在内置 Maven（03-A2A协议/a2a-demo/tools）。请先安装 Maven 3.9+。'
    }
}

# 复用阿里云镜像 settings（若存在），加速依赖下载
$settings = Join-Path $root '..\..\03-A2A协议\a2a-demo\tools\settings.xml'
$mvnArgs = @('spring-boot:run')
if (Test-Path $settings) {
    $mvnArgs = @('-s', (Resolve-Path $settings).Path) + $mvnArgs
}

Write-Host '启动 OpenAPI Demo（端口 8081）...' -ForegroundColor Cyan
Write-Host 'Swagger UI : http://localhost:8081/swagger-ui.html' -ForegroundColor Green
Write-Host 'API JSON   : http://localhost:8081/v3/api-docs/v1' -ForegroundColor Green
Write-Host '按 Ctrl+C 停止服务。' -ForegroundColor DarkGray

& $mvn @mvnArgs
