@echo off

REM Ambil direktori tempat file .bat ini berada
set BASEDIR=%~dp0

REM Hapus tanda kutip jika ada (optional tapi aman)
set BASEDIR=%BASEDIR:"=%

REM Set path JavaFX SDK (relatif dari BASEDIR)
set FX=%BASEDIR%build\openjfx-24.0.2_windows-x64_bin-sdk\javafx-sdk-24.0.2\lib

REM Jalankan timbangan.jar yang ada di folder ini
java --module-path "%FX%" --add-modules javafx.controls,javafx.fxml -jar "%BASEDIR%\timbangan.jar"
pause
