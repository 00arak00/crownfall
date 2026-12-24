#!/bin/sh
set -eu
# Run in the root of a complete, already built CoffeeMud test installation.
test -f CROWNFALL_SOURCES.txt
test -f lib/js.jar
CP=.:lib/js.jar:lib/jzlib.jar
javac -source 8 -target 8 -encoding UTF-8 -cp "$CP" -sourcepath "" -d . @CROWNFALL_SOURCES.txt
while IFS= read -r testclass; do
  java -cp "$CP" "$testclass"
done < CROWNFALL_TESTS.txt
printf '%s\n' 'Stage 92 cumulative Java tests completed successfully.'
