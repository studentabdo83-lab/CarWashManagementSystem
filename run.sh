#!/bin/sh
# Compile and run the project without NetBeans.
set -e
mkdir -p build/classes
find src -name "*.java" > build/sources.txt
javac -d build/classes @build/sources.txt
java -cp build/classes Main
