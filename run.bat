@echo off
rem Compile and run the project without NetBeans.
if not exist build\classes mkdir build\classes
dir /s /b src\*.java > build\sources.txt
javac -d build\classes @build\sources.txt
if errorlevel 1 goto end
java -cp build\classes Main
:end
