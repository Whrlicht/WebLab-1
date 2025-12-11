@echo off
chcp 65001 >nul
echo ========================================
echo 上传Lab3项目到GitHub仓库
echo ========================================
echo.

REM 检查git是否安装
where git >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到Git，请先安装Git
    echo 下载地址: https://git-scm.com/download/win
    pause
    exit /b 1
)

echo [1/7] 检查Git状态...
if not exist .git (
    echo [2/7] 初始化Git仓库...
    git init
    if %errorlevel% neq 0 (
        echo [错误] Git初始化失败
        pause
        exit /b 1
    )
) else (
    echo [2/7] Git仓库已存在
)

echo [3/7] 添加远程仓库...
git remote remove origin 2>nul
git remote add origin https://github.com/Whrlicht/WebLab-1.git
if %errorlevel% neq 0 (
    echo [错误] 添加远程仓库失败
    pause
    exit /b 1
)

echo [4/7] 获取远程分支信息...
git fetch origin
if %errorlevel% neq 0 (
    echo [警告] 获取远程分支失败，可能是新仓库或网络问题
)

echo [5/7] 创建并切换到labfinal3分支...
git checkout -b labfinal3 2>nul
if %errorlevel% neq 0 (
    git checkout labfinal3
    if %errorlevel% neq 0 (
        echo [错误] 创建/切换分支失败
        pause
        exit /b 1
    )
)

echo [6/7] 添加所有文件...
git add .
if %errorlevel% neq 0 (
    echo [错误] 添加文件失败
    pause
    exit /b 1
)

echo [7/7] 提交更改...
git commit -m "Lab3: 快递物流管理系统 - 基于DDD的实现"
if %errorlevel% neq 0 (
    echo [警告] 提交失败，可能没有更改需要提交
)

echo.
echo ========================================
echo 准备推送到远程仓库...
echo ========================================
echo.
echo 请确认以下信息:
echo - 远程仓库: https://github.com/Whrlicht/WebLab-1.git
echo - 分支名称: labfinal3
echo.
set /p confirm="是否现在推送到远程仓库? (Y/N): "
if /i "%confirm%"=="Y" (
    echo.
    echo 正在推送到 origin/labfinal3...
    git push -u origin labfinal3
    if %errorlevel% equ 0 (
        echo.
        echo ========================================
        echo [成功] 项目已成功上传到GitHub!
        echo ========================================
        echo 仓库地址: https://github.com/Whrlicht/WebLab-1/tree/labfinal3
    ) else (
        echo.
        echo [错误] 推送失败，请检查:
        echo 1. 网络连接是否正常
        echo 2. 是否有推送权限
        echo 3. GitHub认证是否配置正确
        echo.
        echo 提示: 如果使用HTTPS，可能需要输入GitHub用户名和密码/Token
        echo       如果使用SSH，请确保SSH密钥已配置
    )
) else (
    echo.
    echo 已取消推送。您可以稍后使用以下命令手动推送:
    echo   git push -u origin labfinal3
)

echo.
pause

