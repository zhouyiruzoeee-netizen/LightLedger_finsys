# PowerShell构建脚本
Write-Host "开始构建Vue项目..." -ForegroundColor Green

# 检查Node.js是否已安装
if (!(Get-Command node -ErrorAction SilentlyContinue)) {
    Write-Host "错误: 未找到Node.js，请先安装Node.js" -ForegroundColor Red
    exit 1
}

# 检查package.json是否存在
if (!(Test-Path "package.json")) {
    Write-Host "错误: 未找到package.json文件" -ForegroundColor Red
    exit 1
}

# 尝试安装依赖
Write-Host "正在安装依赖..." -ForegroundColor Yellow
$npmInstall = Start-Process -FilePath "npm" -ArgumentList "install" -Wait -NoNewWindow -PassThru

if ($npmInstall.ExitCode -ne 0) {
    Write-Host "依赖安装失败" -ForegroundColor Red
    exit 1
}

Write-Host "依赖安装完成" -ForegroundColor Green

# 执行构建
Write-Host "开始构建项目..." -ForegroundColor Yellow
$npmBuild = Start-Process -FilePath "npm" -ArgumentList "run build" -Wait -NoNewWindow -PassThru

if ($npmBuild.ExitCode -eq 0) {
    Write-Host "构建成功！生成的文件位于 dist/ 目录" -ForegroundColor Green
    Write-Host "您可以将 dist/ 目录中的文件部署到您的Web服务器" -ForegroundColor Green
} else {
    Write-Host "构建失败" -ForegroundColor Red
    exit 1
}