@echo off
if "%1"=="test" (call "%~dp0run-tests.bat") else (call "%~dp0run.bat")
