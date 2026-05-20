#!/bin/bash
echo "============================================"
echo "  JavaFX Multi-Client Chat App"
echo "============================================"
echo "Building..."
mvn clean compile -q
if [ $? -ne 0 ]; then echo "BUILD FAILED."; exit 1; fi
echo "Starting..."
mvn javafx:run
