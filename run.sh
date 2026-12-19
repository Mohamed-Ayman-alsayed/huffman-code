
#!/usr/bin/env bash

cd "$(dirname "$0")" || exit 1

echo "Compiling Java files..."

javac HuffmanCodec.java HuffmanApp.java

if [ $? -ne 0 ]; then
    echo "Compilation failed."
    exit 1
fi

echo "Running Huffman application..."

java HuffmanApp
