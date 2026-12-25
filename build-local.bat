@echo off
set GRADLE_HOME=C:\Program Files\gradle\gradle-9.9.4
"%GRADLE_HOME%\bin\gradle.bat" -p "%~dp0." %*