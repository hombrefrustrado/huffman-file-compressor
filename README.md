# Huffman Text File Compressor

A lightweight, lossless text file compressor and decompressor written in Java using **Huffman coding**. It compresses plain text files into bit-packed binary files and reconstructs the exact original text using a serialized Huffman tree.

## Features

- **Lossless bit-level compression**: Encodes characters into variable-length prefix-free binary codes packed into raw bytes.
- **Exact decompression**: Stores the serialized Huffman tree and original character count in a master key file to cleanly handle trailing padding bits.
- **Zero external dependencies**: Built entirely with the Java Standard Library.
- **Sample test files**: Includes sample inputs of varying sizes (up to ~2 MB) under `src/FicherosDePrueba/`.

## Project Structure

```text
.
├── MANIFEST.MF
└── src/
    ├── FicherosDePrueba/          # Sample text files for testing
    │   ├── a.txt
    │   ├── b.txt
    │   ├── loreIpsum.txt
    │   └── sample-2mb-text-file.txt
    ├── JFLEX/
    │   ├── Main.java              # Entry point, file I/O, Codificar / Decodificar
    │   ├── HuffmanCoding.java     # Tree construction, code generation, bit packing/unpacking
    │   ├── Nodo.java              # Serializable Huffman tree node
    │   └── ClavesArchivoMaestro.java  # Container for the tree root and character count
    └── Test.java                  # Scratch/test file
```

## How It Works

### Compression (`Main.Codificar`)
1. Reads the input text file in a single pass using `BufferedReader`, simultaneously counting character frequencies and buffering the content.
2. Builds the Huffman tree via a min-heap (`PriorityQueue<Nodo>`).
3. Traverses the tree to generate binary prefix codes for each character (`0` for left, `1` for right).
4. Packs the resulting bitstream into a `byte[]` (right-padding the final byte with `0`s if needed).
5. Writes two outputs:
   - The **compressed binary file**.
   - The **master key file** containing the serialized Huffman tree root and the original character count.

### Decompression (`Main.Decodificar`)
1. Deserializes the Huffman tree root and original character count from the master key file.
2. Reads the compressed binary file bit by bit, traversing the tree from root to leaf.
3. Emits each decoded character and stops as soon as the original character count is reached (ignoring any padding bits in the final byte).
4. Writes the reconstructed text to the output file.

## Getting Started

### Prerequisites
- **JDK 11 or higher** (uses `InputStream.readAllBytes` and `Files.readString`).

### Compile & Run

From the repository root:

```bash
javac -d out src/JFLEX/*.java
java -cp out JFLEX.Main
```

By default, `Main.main` compresses `src/FicherosDePrueba/sample-2mb-text-file.txt` into `nuevo_archivo.txt` (with metadata in `archivo_maestro.txt`) and then decodes it back to `nuevo_archivo2.txt`.

### Programmatic Usage

```java
// Compress
Main.Codificar("input.txt", "compressed.bin", "master.key");

// Decompress
Main.Decodificar("compressed.bin", "decoded.txt", "master.key");
```

## Design & Refactoring Decisions

- **Replaced JFlex with `BufferedReader`**:
  Originally, character frequency analysis was performed by a JFlex-generated scanner (`AnalizadorLexico.lex` -> `Lector.java`) using a single catch-all rule (`[^]`). Because the compressor only needs character-by-character frequency counts rather than lexical tokenization, JFlex introduced unnecessary tooling and generated boilerplate. Replacing it with Java's built-in `BufferedReader` eliminated the external dependency and simplified the codebase. *(The `JFLEX` package name is currently preserved from the initial version.)*

- **Single-pass file reading during compression**:
  Earlier versions read the source file twice—once to count character frequencies and a second time to load the text for encoding. Combining frequency counting and text buffering (`StringBuilder`) into a single `BufferedReader` loop avoids redundant disk I/O, which is especially noticeable on multi-megabyte files.

- **Exact character count for padding-safe decoding**:
  Since encoded bitstreams are rarely a multiple of 8 bits, the last byte is zero-padded on the right. Persisting the original character count alongside the serialized Huffman tree guarantees that decompression terminates at the exact end of the message without decoding trailing padding bits as extra characters.
