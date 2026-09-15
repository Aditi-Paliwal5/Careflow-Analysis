@echo off
setlocal
cd /d "%~dp0"
if exist target\sources.txt del target\sources.txt
if not exist target\classes mkdir target\classes
where java >nul 2>nul || (echo Java 17+ is required. && exit /b 1)
where javac >nul 2>nul || (echo JDK javac is required. && exit /b 1)
for /R src\main\java %%f in (*.java) do echo %%f>>target\sources.txt
javac -encoding UTF-8 -cp "lib\h2-2.3.232.jar" -d target\classes @target\sources.txt || exit /b 1
xcopy /E /I /Y src\main\resources target\classes >nul
java -cp "target\classes;lib\h2-2.3.232.jar" com.careflow.Main
