#!/bin/bash
echo "runNativeApp -> SCRIPT AVVIATO" >> /tmp/native_debug.log
cd "$(dirname "$0")"
cd JavaApp
java -jar JavaSudokuSolver.jar 2>> /tmp/native_debug.log
