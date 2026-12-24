@echo off
setlocal
javac -source 8 -target 8 -encoding UTF-8 -cp ".;lib\js.jar;lib\jzlib.jar" -sourcepath "" -d . ^
  com\planet_ink\coffee_mud\Libraries\Crownfall5eCombat.java ^
  com\planet_ink\coffee_mud\Libraries\Crownfall5eCharacterData.java ^
  com\planet_ink\coffee_mud\Commands\Crownfall5e\Crownfall5e.java ^
  com\planet_ink\coffee_mud\Libraries\MUDFight.java
if errorlevel 1 exit /b 1
javac -source 8 -target 8 -encoding UTF-8 -cp ".;lib\js.jar;lib\jzlib.jar" -sourcepath "" -d . ^
  com\planet_ink\coffee_mud\Libraries\Crownfall5eCharacterDataTest.java ^
  com\planet_ink\coffee_mud\Libraries\Crownfall5eCombatTest.java
if errorlevel 1 exit /b 1
echo Crownfall 5e Stage 8 compiled.
