$ErrorActionPreference = "Stop"

# ==================== 配置区域 (请根据实际情况修改) ====================
# 请在复现时修改以下配置，或设置对应的环境变量
$DB_USER = if ($env:TRAFFIC_DB_USER) { $env:TRAFFIC_DB_USER } else { "YOUR_DB_USER" }
$DB_PASSWORD = if ($env:TRAFFIC_DB_PASSWORD) { $env:TRAFFIC_DB_PASSWORD } else { "YOUR_DB_PASSWORD" }
# ================================================================

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$serverDir = Join-Path $root "server"
$clientDir = Join-Path $root "maven"
$springDir = Join-Path $root "Spring Initializr"
$mapDir = Join-Path $root "mappp"
$vueDir = Join-Path $root "vue2"
$nodeExe = "C:\Users\HP\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin\node.exe"
$logDir = Join-Path $root "logs"
$null = New-Item -ItemType Directory -Force -Path $logDir

function Stop-Port($port) {
    $processIds = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue |
        Where-Object { $_.State -eq "Listen" } |
        Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($processId in $processIds) {
        if ($processId -and $processId -ne 0) {
            Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
        }
    }
}

function Start-ServiceProcess($name, $workDir, $command) {
    $stdout = Join-Path $logDir "$name.out.log"
    $stderr = Join-Path $logDir "$name.err.log"
    $args = @(
        "-NoProfile",
        "-ExecutionPolicy", "Bypass",
        "-Command",
        "Set-Location -LiteralPath '$workDir'; $command"
    )
    Start-Process -FilePath "powershell.exe" `
        -ArgumentList $args `
        -WorkingDirectory $workDir `
        -RedirectStandardOutput $stdout `
        -RedirectStandardError $stderr `
        -WindowStyle Hidden
}

function Wait-Port($port, $name, $seconds) {
    for ($i = 0; $i -lt $seconds; $i++) {
        $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conn) {
            Write-Host "$name ready on $port"
            return $true
        }
        Start-Sleep -Seconds 1
    }
    Write-Host "$name not ready on $port"
    return $false
}

Write-Host "Preparing database ..."
mysql --user="$DB_USER" --password="$DB_PASSWORD" --execute="CREATE DATABASE IF NOT EXISTS car_data DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci; USE car_data; CREATE TABLE IF NOT EXISTS car (id BIGINT NOT NULL AUTO_INCREMENT, car_id VARCHAR(20) NOT NULL, longitude DECIMAL(11, 6) NOT NULL, latitude DECIMAL(10, 6) NOT NULL, speed DECIMAL(6, 2) NOT NULL, type VARCHAR(20) NOT NULL, timestamp TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), PRIMARY KEY (id), INDEX idx_car_latest (car_id, id), INDEX idx_car_time (timestamp), INDEX idx_car_type (type)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;"

Write-Host "Stopping old app ports ..."
8090,8080,8085,8081 | ForEach-Object { Stop-Port $_ }
Start-Sleep -Seconds 2

Write-Host "Starting receiver ..."
Start-ServiceProcess "server" $serverDir "mvn compile exec:java '-Dexec.mainClass=org.example.Main'"
Wait-Port 8090 "receiver" 60 | Out-Null

Write-Host "Starting simulator ..."
Start-ServiceProcess "simulator" $clientDir "mvn compile exec:java '-Dexec.mainClass=org.example.AppClientHello'"
Start-Sleep -Seconds 5

Write-Host "Starting Spring API ..."
Start-ServiceProcess "spring" $springDir "mvn spring-boot:run"
Wait-Port 8080 "spring" 90 | Out-Null

Write-Host "Starting map service ..."
Start-ServiceProcess "map" $mapDir "mvn compile exec:java '-Dexec.mainClass=com.example.MapServer'"
Wait-Port 8085 "map" 60 | Out-Null

Write-Host "Starting Vue frontend ..."
if (Test-Path -LiteralPath $nodeExe) {
    Start-ServiceProcess "vue" $vueDir "& '$nodeExe' '.\node_modules\vite\bin\vite.js' --host 127.0.0.1 --port 8081"
} else {
    Start-ServiceProcess "vue" $vueDir "npm run dev -- --host 127.0.0.1 --port 8081"
}
Wait-Port 8081 "vue" 60 | Out-Null

Write-Host "Done. Logs: $logDir"
Write-Host "Frontend: http://127.0.0.1:8081/"
Write-Host "Map: http://localhost:8085/map.html"