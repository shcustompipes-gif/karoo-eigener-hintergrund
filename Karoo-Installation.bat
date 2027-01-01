@echo off
setlocal
cd /d "%~dp0"
set "FEHLER="
title Apps auf dem Karoo installieren
if not exist "*.apk" (
  echo Die Apps fehlen. Bitte zuerst das ZIP komplett entpacken.
  goto ende
)
call :suche
if defined ADB goto bereit
echo ADB fehlt und wird jetzt direkt von Google geladen, etwa 10 MB.
"%SystemRoot%\System32\curl.exe" -fL --retry 2 -o "platform-tools.zip" "https://dl.google.com/android/repository/platform-tools-latest-windows.zip"
if errorlevel 1 (
  echo Der Download ist fehlgeschlagen. Bitte die Internetverbindung pruefen.
  goto ende
)
"%SystemRoot%\System32\tar.exe" -xf "platform-tools.zip"
if errorlevel 1 (
  echo Das Entpacken ist fehlgeschlagen.
  goto ende
)
del "platform-tools.zip"
call :suche
if not defined ADB (
  echo ADB wurde nach dem Download nicht gefunden.
  goto ende
)
:bereit
echo.
echo Karoo einschalten, entsperren und per USB anschliessen.
echo Erscheint am Karoo "USB-Debugging zulassen?", bitte bestaetigen.
echo Andere Android-Geraete vorher abstecken.
echo Warte auf den Karoo. Abbrechen mit Strg+C.
"%ADB%" -d wait-for-device
set "HERSTELLER="
set "MODELL="
for /f "delims=" %%m in ('""%ADB%" -d shell getprop ro.product.manufacturer"') do set "HERSTELLER=%%m"
for /f "delims=" %%m in ('""%ADB%" -d shell getprop ro.product.model"') do set "MODELL=%%m"
echo.
echo Gefundenes Geraet: %HERSTELLER% %MODELL%
choice /c JN /m "Ist das dein Karoo"
if errorlevel 2 goto ende
echo.
for %%f in (*.apk) do (
  echo Installiere %%f
  "%ADB%" -d install -r "%%f"
  if errorlevel 1 set "FEHLER=1"
)
if defined FEHLER (
  echo.
  echo Mindestens eine Installation ist fehlgeschlagen. Bitte die Meldung oben als Issue auf GitHub melden.
  goto ende
)
echo.
echo Auf dem Karoo gefunden:
"%ADB%" -d shell pm list packages de.karoo
echo.
echo Installiert. Bitte den Karoo jetzt neu starten.
:ende
echo.
pause
exit /b

:suche
set "ADB="
if exist "%~dp0platform-tools\adb.exe" set "ADB=%~dp0platform-tools\adb.exe"
if not defined ADB for /f "delims=" %%a in ('where adb 2^>nul') do if not defined ADB set "ADB=%%a"
if not defined ADB if exist "%LOCALAPPDATA%\Microsoft\WinGet\Links\adb.exe" set "ADB=%LOCALAPPDATA%\Microsoft\WinGet\Links\adb.exe"
if not defined ADB if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
exit /b
