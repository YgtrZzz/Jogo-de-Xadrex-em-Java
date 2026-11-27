@echo off
setlocal
if "%PATH_TO_FX%"=="" set "PATH_TO_FX=C:\java-libs\javafx-sdk-25.0.2\lib"
if not exist "%PATH_TO_FX%\javafx.controls.jar" (
    echo JavaFX SDK nao encontrado em "%PATH_TO_FX%".
    echo Defina a variavel de ambiente PATH_TO_FX apontando para a pasta lib do JavaFX SDK.
    exit /b 1
)
if not exist bin mkdir bin
javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml -d bin src\boardgame\*.java src\chess\*.java src\chess\pieces\*.java src\gui\listeners\*.java src\gui\util\*.java src\gui\*.java src\application\*.java
if errorlevel 1 exit /b 1
if not exist bin\gui mkdir bin\gui
copy /Y src\gui\*.fxml bin\gui\ >nul
copy /Y src\gui\*.css bin\gui\ >nul
echo Build concluido com sucesso!
