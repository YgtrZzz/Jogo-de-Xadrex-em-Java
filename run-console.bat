@echo off
setlocal
if not exist bin\application\Program.class (
    if not exist bin mkdir bin
    javac -d bin src\boardgame\*.java src\chess\*.java src\chess\pieces\*.java src\application\UI.java src\application\Program.java
    if errorlevel 1 exit /b 1
)
java -cp bin application.Program
