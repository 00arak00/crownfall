@echo off
setlocal
rem Run in the root of a complete, already built CoffeeMud test installation.
if not exist "CROWNFALL_SOURCES.txt" (echo Missing CROWNFALL_SOURCES.txt & exit /b 1)
if not exist "lib\js.jar" (echo Missing CoffeeMud dependencies & exit /b 1)
set "CP=.;lib\js.jar;lib\jzlib.jar"
javac -source 8 -target 8 -encoding UTF-8 -cp "%CP%" -sourcepath "" -d . @CROWNFALL_SOURCES.txt
if errorlevel 1 exit /b 1
for /f "usebackq delims=" %%T in ("CROWNFALL_TESTS.txt") do (
 java -cp "%CP%" %%T
 if errorlevel 1 exit /b 1
)
echo Stage 92 cumulative Java tests completed successfully.
endlocal
