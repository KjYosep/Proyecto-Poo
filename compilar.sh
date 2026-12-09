#!/bin/sh
# Proyecto final POO - Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name '*.java') && echo "Compilacion terminada."
