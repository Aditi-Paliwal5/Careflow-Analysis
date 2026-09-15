@echo off
setlocal
cd /d "%~dp0"
if exist target\sources.txt del target\sources.txt
if exist target\tests.txt del target\tests.txt
if not exist target\classes mkdir target\classes
if not exist target\test-classes mkdir target\test-classes
for /R src\main\java %%f in (*.java) do echo %%f>>target\sources.txt
javac -encoding UTF-8 -cp "lib\h2-2.3.232.jar" -d target\classes @target\sources.txt || exit /b 1
xcopy /E /I /Y src\main\resources target\classes >nul
for /R src\test\java %%f in (*.java) do echo %%f>>target\tests.txt
javac -encoding UTF-8 -cp "target\classes;lib\h2-2.3.232.jar" -d target\test-classes @target\tests.txt || exit /b 1
java -cp "target\classes;target\test-classes;lib\h2-2.3.232.jar" com.careflow.TestSuite
