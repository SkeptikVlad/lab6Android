@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $base='https://raw.githubusercontent.com/gradle/gradle/v9.3.1/'; $ProgressPreference='SilentlyContinue'; Invoke-WebRequest -UseBasicParsing ($base+'gradle/wrapper/gradle-wrapper.jar') -OutFile 'gradle/wrapper/gradle-wrapper.jar'; $expected=(Invoke-RestMethod 'https://services.gradle.org/distributions/gradle-9.3.1-wrapper.jar.sha256').Trim(); if ((Get-FileHash 'gradle/wrapper/gradle-wrapper.jar' -Algorithm SHA256).Hash -ne $expected) { Remove-Item 'gradle/wrapper/gradle-wrapper.jar'; throw 'Gradle wrapper checksum mismatch' }; Invoke-WebRequest -UseBasicParsing ($base+'gradlew.bat') -OutFile 'gradlew.bat'; Invoke-WebRequest -UseBasicParsing ($base+'gradlew') -OutFile 'gradlew'; Write-Host 'Gradle Wrapper ready.'"
if errorlevel 1 echo Setup failed. Check internet connection and try again.
pause
