#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$ROOT_DIR/build"
CLASSES_DIR="$BUILD_DIR/classes"
JAR_FILE="$BUILD_DIR/huffman.jar"

rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"

echo "Compiling Java sources..."
javac -d "$CLASSES_DIR" "$ROOT_DIR"/src/JFLEX/*.java

echo "Packaging executable JAR..."
jar cfm "$JAR_FILE" "$ROOT_DIR/MANIFEST.MF" -C "$CLASSES_DIR" .

echo "Build complete: $JAR_FILE"
echo "Run with: java -jar build/huffman.jar --help"
