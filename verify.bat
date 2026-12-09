@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ============================================================
echo  log-mask 本地验证脚本
echo ============================================================
echo.

echo [1/3] 检查环境
where java >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 java，请先运行 install-jdk8-maven.ps1 并重开终端
    goto end
)
java -version 2>&1
echo.
where mvn >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 mvn，请先运行 install-jdk8-maven.ps1 并重开终端
    goto end
)
call mvn -v 2>&1 | findstr /i "Apache Maven"
echo.

echo [2/3] 编译 + 单元测试
call mvn clean test
if errorlevel 1 (
    echo.
    echo ============================================================
    echo  [失败] 编译或测试未通过，请把上面完整输出贴回给助手
    echo ============================================================
    goto end
)

echo.
echo [3/3] 运行 Demo（观察日志中的脱敏效果，按 Ctrl+C 结束）
echo   期望看到：phone=138****5678  password=******  ssn 被脱敏
echo.
call mvn -pl log-mask-samples -am spring-boot:run

:end
echo.
pause