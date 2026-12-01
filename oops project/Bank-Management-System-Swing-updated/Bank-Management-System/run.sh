#!/usr/bin/env bash
set -e
mkdir -p out
javac -d out src/bank/exception/*.java src/bank/model/*.java src/bank/service/*.java src/bank/app/Main.java
java -cp out bank.app.Main
