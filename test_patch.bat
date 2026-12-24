@echo off
setlocal
java -cp . com.planet_ink.coffee_mud.Libraries.Crownfall5eCharacterDataTest
if errorlevel 1 exit /b 1
java -cp . com.planet_ink.coffee_mud.Libraries.Crownfall5eCombatTest
if errorlevel 1 exit /b 1
echo Stage 8 unit tests passed.
