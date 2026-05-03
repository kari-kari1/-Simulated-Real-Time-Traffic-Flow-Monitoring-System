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

function Start-NamedWindow($title, $workDir, $command) {
    $cmd = "title $title && cd /d `"$workDir`" && $command"
    Start-Process -FilePath "cmd.exe" -ArgumentList "/k", $cmd -WorkingDirectory $workDir
}

function Wait-Port($port, $name, $seconds) {
    Write-Host "Waiting for $name on port $port ..."
    for ($i = 0; $i -lt $seconds; $i++) {
        $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conn) {
            Write-Host "$name is ready."
            return
        }
        Start-Sleep -Seconds 1
    }
    Write-Host "$name is not detected yet. Continuing anyway."
}

Write-Host "Checking MySQL $DB_USER/****** and car_data ..."
mysql --user="$DB_USER" --password="$DB_PASSWORD" --execute="CREATE DATABASE IF NOT EXISTS car_data DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci; USE car_data; CREATE TABLE IF NOT EXISTS car (id BIGINT NOT NULL AUTO_INCREMENT, car_id VARCHAR(20) NOT NULL, longitude DECIMAL(11, 6) NOT NULL, latitude DECIMAL(10, 6) NOT NULL, speed DECIMAL(6, 2) NOT NULL, type VARCHAR(20) NOT NULL, timestamp TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3), PRIMARY KEY (id), INDEX idx_car_latest (car_id, id), INDEX idx_car_time (timestamp), INDEX idx_car_type (type)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;"
if ($LASTEXITCODE -ne 0) {
    Write-Host "MySQL check failed. Please confirm your MySQL credentials (set TRAFFIC_DB_USER and TRAFFIC_DB_PASSWORD environment variables)." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "Starting traffic receiver ..."
Start-NamedWindow "Traffic Receiver 8090" $serverDir "mvn exec:java -Dexec.mainClass=org.example.Main"
Wait-Port 8090 "traffic receiver" 45

Write-Host "Starting data simulator ..."
Start-NamedWindow "Traffic Simulator" $clientDir "mvn exec:java -Dexec.mainClass=org.example.AppClientHello"
Start-Sleep -Seconds 4

Write-Host "Starting Spring API ..."
Start-NamedWindow "Spring API 8080" $springDir "mvn spring-boot:run"
Wait-Port 8080 "Spring API" 60

Write-Host "Starting map service ..."
Start-NamedWindow "Map Service 8085" $mapDir "mvn exec:java -Dexec.mainClass=com.example.MapServer"
Wait-Port 8085 "map service" 45

Write-Host "Starting Vue frontend ..."
if (Test-Path -LiteralPath $nodeExe) {
    Start-NamedWindow "Vue Frontend 8081" $vueDir "`"$nodeExe`" `".\node_modules\vite\bin\vite.js`" --host 127.0.0.1 --port 8081"
} else {
    Start-NamedWindow "Vue Frontend 8081" $vueDir "npm run dev"
}
Wait-Port 8081 "Vue frontend" 45

Write-Host ""
Write-Host "All services were started." -ForegroundColor Green
Write-Host "Frontend: http://127.0.0.1:8081/"
Write-Host "Map:      http://localhost:8085/map.html"
Start-Process "http://127.0.0.1:8081/"
Read-Host "Press Enter to close this launcher window. Service windows will keep running"