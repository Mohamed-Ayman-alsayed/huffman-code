# Huffman Coding Lab

A small Java Swing app for exploring Huffman coding. It counts Unicode symbols, sorts them by frequency, builds deterministic Huffman codes, encodes and decodes text, and reports the bit cost.

## Run on Windows

Double-click `run.bat`, or open a terminal in this folder and run:

```text
javac HuffmanCodec.java HuffmanApp.java
java HuffmanApp
```

Java 17 or newer is required. No third-party libraries are needed.

## Use

1. Type or paste text into Source text.
2. Click Build table to view symbol counts and Huffman codes, or click Encode text to build the table and encode the source.
3. The bitstream is also copied to the decoder input. Click Decode bits to decode it; you can edit or paste another bitstream first.
4. Check Cost report for the baseline and Huffman data bit counts, average bits per symbol, compressed percentage, and savings.

Symbols are Unicode code points. Equal-frequency symbols are sorted by code point, and tree ties are resolved deterministically. A one-symbol input uses code `0`.

## Cost-report note

The baseline is 8 bits per Unicode code point. The Huffman figure counts only encoded data bits; the Huffman table, headers, and byte-padding are not included. This app demonstrates coding and does not write a packed compressed file.

## Run the tests

```text
javac HuffmanCodec.java HuffmanCodecTest.java
java HuffmanCodecTest
```
