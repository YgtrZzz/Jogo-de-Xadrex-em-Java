@echo off
setlocal
if "%PATH_TO_FX%"=="" set "PATH_TO_FX=C:\java-libs\javafx-sdk-25.0.2\lib"
if not exist bin\application\ChessGuiApp.class call build-gui.bat
if errorlevel 1 exit /b 1
java --enable-native-access=javafx.graphics --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml -cp bin application.ChessGuiApp
