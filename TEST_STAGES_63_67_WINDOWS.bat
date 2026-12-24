@echo off
setlocal
set "CP=.;lib\js.jar;lib\jzlib.jar"
javac -source 8 -target 8 -encoding UTF-8 -cp "%CP%" -d . com\planet_ink\coffee_mud\Libraries\Crownfall5eFoeSlayer.java com\planet_ink\coffee_mud\Libraries\Crownfall5eFoeSlayerTest.java
if errorlevel 1 exit /b 1
java -cp "%CP%" com.planet_ink.coffee_mud.Libraries.Crownfall5eFoeSlayerTest
if errorlevel 1 exit /b 1
javac -source 8 -target 8 -encoding UTF-8 -cp "%CP%" -d . com\planet_ink\coffee_mud\Libraries\Crownfall5eFeralSenses.java com\planet_ink\coffee_mud\Libraries\Crownfall5eFeralSensesTest.java
if errorlevel 1 exit /b 1
java -cp "%CP%" com.planet_ink.coffee_mud.Libraries.Crownfall5eFeralSensesTest
if errorlevel 1 exit /b 1
javac -source 8 -target 8 -encoding UTF-8 -cp "%CP%" -d . com\planet_ink\coffee_mud\Libraries\Crownfall5eBeastSpells.java com\planet_ink\coffee_mud\Libraries\Crownfall5eBeastSpellsTest.java
if errorlevel 1 exit /b 1
java -cp "%CP%" com.planet_ink.coffee_mud.Libraries.Crownfall5eBeastSpellsTest
if errorlevel 1 exit /b 1
javac -source 8 -target 8 -encoding UTF-8 -cp "%CP%" -d . com\planet_ink\coffee_mud\Libraries\Crownfall5ePaladinAuras.java com\planet_ink\coffee_mud\Libraries\Crownfall5ePaladinAurasTest.java
if errorlevel 1 exit /b 1
java -cp "%CP%" com.planet_ink.coffee_mud.Libraries.Crownfall5ePaladinAurasTest
if errorlevel 1 exit /b 1
javac -source 8 -target 8 -encoding UTF-8 -cp "%CP%" -d . com\planet_ink\coffee_mud\Libraries\Crownfall5eDestroyUndead.java com\planet_ink\coffee_mud\Libraries\Crownfall5eDestroyUndeadTest.java
if errorlevel 1 exit /b 1
java -cp "%CP%" com.planet_ink.coffee_mud.Libraries.Crownfall5eDestroyUndeadTest
if errorlevel 1 exit /b 1
