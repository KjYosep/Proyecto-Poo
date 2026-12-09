@echo off
rem Proyecto final POO - Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
if not exist bin mkdir bin
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -cp "lib/*" -d bin @fuentes.txt
del fuentes.txt
echo Compilacion terminada.
