@echo off
setlocal
rem Dong goi Hobo Tracking thanh dist\HoboTracking\HoboTracking.exe
rem Yeu cau: JDK 25 tro len (co jpackage) va Maven.
cd /d "%~dp0"

set "JPACKAGE=jpackage"
if defined JAVA_HOME set "JPACKAGE=%JAVA_HOME%\bin\jpackage.exe"

where mvn >nul 2>nul
if errorlevel 1 (
    echo [LOI] Khong tim thay Maven. Hay cai Maven va them vao PATH.
    exit /b 1
)
"%JPACKAGE%" --version >nul 2>nul
if errorlevel 1 (
    echo [LOI] Khong tim thay jpackage. Hay dat JAVA_HOME tro toi JDK 25 tro len.
    exit /b 1
)

echo [1/3] Build va chay test...
call mvn -q clean package
if errorlevel 1 (
    echo [LOI] Build hoac test that bai.
    exit /b 1
)

echo [2/3] Chuan bi file dong goi...
mkdir target\jpackage-input
copy /y target\hobo-tracking-1.0.0-fat.jar target\jpackage-input\ >nul
if errorlevel 1 exit /b 1
if exist dist\HoboTracking rmdir /s /q dist\HoboTracking
if exist dist\HoboTracking (
    echo [LOI] Khong xoa duoc dist\HoboTracking. Hay tat ung dung dang chay roi thu lai.
    exit /b 1
)

echo [3/3] Tao file .exe...
"%JPACKAGE%" --type app-image --name HoboTracking --app-version 1.0.0 ^
    --input target\jpackage-input ^
    --main-jar hobo-tracking-1.0.0-fat.jar ^
    --main-class vn.edu.hust.hobotracking.Launcher ^
    --java-options "--enable-native-access=ALL-UNNAMED" ^
    --java-options "-Dfile.encoding=UTF-8" ^
    --dest dist
if errorlevel 1 (
    echo [LOI] jpackage that bai.
    exit /b 1
)

echo Hoan tat: dist\HoboTracking\HoboTracking.exe
