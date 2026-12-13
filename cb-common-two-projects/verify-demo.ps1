# cb-common-demo 端到端验证脚本（可重复运行）
# 作用：启动独立 demo 的 fat jar（8088），验证 HTTP traceId 自动生成/透传、POST echo、WebSocket 收发，最后自动停止进程。
# 注意：只操作本脚本启动的 java 进程与 8088 端口，不影响机器上其他服务（如 8080 的 Python 影音服务）。
$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$dm   = Join-Path $root 'cb-common-demo'
$jar  = Join-Path $dm 'target\cb-common-demo-1.0.0-SNAPSHOT.jar'
$java = Join-Path $env:JAVA_HOME 'bin\java.exe'
$out  = Join-Path $dm 'run.out.log'
$err  = Join-Path $dm 'run.err.log'
$port = 8088

function Get-HeaderValue($resp, $name) {
    foreach ($k in $resp.Headers.Keys) {
        if ($k -ieq $name) {
            $v = $resp.Headers[$k]
            if ($v -is [System.Array]) { return [string]$v[0] }
            return [string]$v
        }
    }
    return $null
}

if (-not (Test-Path -LiteralPath $jar)) { throw "未找到 fat jar：$jar，请先在 cb-common-demo 执行 mvn package" }
$existing = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
if ($existing) { throw "端口 $port 已被 PID $($existing.OwningProcess -join ',') 占用，请先释放后再运行本脚本" }

Remove-Item -LiteralPath $out,$err -Force -ErrorAction SilentlyContinue
$proc = Start-Process -FilePath $java -ArgumentList @('-jar', $jar) -WorkingDirectory $dm `
    -RedirectStandardOutput $out -RedirectStandardError $err -PassThru -WindowStyle Hidden
Write-Output "已启动 java PID=$($proc.Id)，等待端口 $port ..."

try {
    $ready = $false
    for ($i = 0; $i -lt 45; $i++) {
        Start-Sleep -Seconds 1
        if ($proc.HasExited) { throw "java 进程提前退出，详见 $err" }
        if (Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue) { $ready = $true; break }
    }
    if (-not $ready) { throw "等待端口 $port 监听超时" }
    Start-Sleep -Seconds 3
    Write-Output "端口 $port 已监听，开始断言..."

    # 1) 无 X-Trace-Id：服务端自动生成 32 位 traceId 并回写响应头
    $r1 = Invoke-WebRequest -UseBasicParsing -Uri "http://127.0.0.1:$port/demo/hello?name=Benson" -Method Get
    $tid1 = Get-HeaderValue $r1 'X-Trace-Id'
    Write-Output ("[HTTP1 自动生成] status=$($r1.StatusCode) X-Trace-Id=$tid1")
    Write-Output ("    body=" + $r1.Content)
    if ($r1.StatusCode -ne 200 -or $tid1 -notmatch '^[a-f0-9]{32}$') { throw "自动生成 traceId 异常：$tid1" }

    # 2) 携带 X-Trace-Id：原样透传并回写
    $r2 = Invoke-WebRequest -UseBasicParsing -Uri "http://127.0.0.1:$port/demo/hello?name=demo" `
        -Headers @{ 'X-Trace-Id' = 'demo-fixed-001' } -Method Get
    $tid2 = Get-HeaderValue $r2 'X-Trace-Id'
    Write-Output ("[HTTP2 透传]     status=$($r2.StatusCode) X-Trace-Id=$tid2")
    if ($tid2 -ne 'demo-fixed-001') { throw "traceId 透传失败：$tid2" }

    # 3) POST echo
    $r3 = Invoke-WebRequest -UseBasicParsing -Uri "http://127.0.0.1:$port/demo/echo" -Method Post `
        -ContentType 'application/json; charset=utf-8' -Body '{"message":"hi"}'
    Write-Output ("[HTTP3 POST echo] status=$($r3.StatusCode) body=" + $r3.Content)
    if ($r3.Content -notmatch 'demo-echo:hi') { throw "echo 返回异常：$($r3.Content)" }

    # 4) WebSocket 握手 + 收发（携带 traceId）
    $ws = New-Object System.Net.WebSockets.ClientWebSocket
    $ws.Options.SetRequestHeader('X-Trace-Id', 'demo-ws-001')
    $ct = [System.Threading.CancellationToken]::None
    $ws.ConnectAsync([Uri]"ws://127.0.0.1:$port/ws/demo", $ct).Wait(10000) | Out-Null
    Write-Output "[WS] 握手状态=$($ws.State)"
    if ($ws.State -ne [System.Net.WebSockets.WebSocketState]::Open) { throw "WS 握手失败：$($ws.State)" }

    $sendBytes = [System.Text.Encoding]::UTF8.GetBytes('hello-ws')
    $sendSeg = [System.ArraySegment[byte]]::new($sendBytes)
    $ws.SendAsync($sendSeg, [System.Net.WebSockets.WebSocketMessageType]::Text, $true, $ct).Wait(5000) | Out-Null

    $buf = New-Object byte[] 4096
    $recvSeg = [System.ArraySegment[byte]]::new($buf)
    $sb = New-Object System.Text.StringBuilder
    do {
        $res = $ws.ReceiveAsync($recvSeg, $ct).Result
        [void]$sb.Append([System.Text.Encoding]::UTF8.GetString($buf, 0, $res.Count))
    } while (-not $res.EndOfMessage)
    $wsMsg = $sb.ToString()
    Write-Output "[WS] 收到回显=$wsMsg"
    if ($wsMsg -notmatch 'demo received: hello-ws') { throw "WS 回显异常：$wsMsg" }

    $ws.CloseAsync([System.Net.WebSockets.WebSocketCloseStatus]::NormalClosure, 'done', $ct).Wait(5000) | Out-Null
    $ws.Dispose()

    Write-Output ""
    Write-Output "===== 全部端到端断言通过（HTTP 自动生成/透传/POST + WebSocket）====="
}
finally {
    if ($proc -and -not $proc.HasExited) {
        Stop-Process -Id $proc.Id -Force
        Write-Output "已停止 java PID=$($proc.Id)"
    }
    Start-Sleep -Seconds 2
    $left = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($left) { Write-Output "警告：端口 $port 仍被 PID $($left.OwningProcess -join ',') 占用" }
    else { Write-Output "端口 $port 已释放" }
}

Write-Output ""
Write-Output '=== 服务端日志中 WS traceId 透传证据（前 3 条）==='
if (Test-Path -LiteralPath $out) {
    $m = Select-String -Path $out -Pattern 'demo-ws-001' -ErrorAction SilentlyContinue | Select-Object -First 3
    if ($m) { $m | ForEach-Object { $line = $_.Line; Write-Output ("  " + $line.Substring(0, [Math]::Min(220, $line.Length))) } }
    else { Write-Output '  （未在日志中匹配到 demo-ws-001，可查看 run.out.log）' }
}
