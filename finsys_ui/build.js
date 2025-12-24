// 构建脚本，用于在PowerShell安全策略限制下构建Vue项目
const { exec } = require('child_process');
const fs = require('fs');
const path = require('path');

console.log('开始构建Vue项目...');

// 检查是否已安装依赖
const nodeModulesPath = path.join(__dirname, 'node_modules');
if (!fs.existsSync(nodeModulesPath)) {
  console.log('未检测到node_modules，正在安装依赖...');
  exec('npm install', (error, stdout, stderr) => {
    if (error) {
      console.error(`安装依赖时出错: ${error.message}`);
      return;
    }
    console.log('依赖安装完成，开始构建...');
    runBuild();
    });
} else {
  console.log('检测到已安装依赖，开始构建...');
  runBuild();
}

function runBuild() {
  exec('npm run build', (error, stdout, stderr) => {
    if (error) {
      console.error(`构建失败: ${error.message}`);
      console.log(stdout);
      console.log(stderr);
      return;
    }
    console.log('构建成功！');
    console.log(stdout);
  });
}