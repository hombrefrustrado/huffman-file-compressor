package JFLEX;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static Map<Character,Integer> Tokens = new HashMap<>();

    public static void imprimirTokens() {

        PriorityQueue<Map.Entry<Character, Integer>> pq = new PriorityQueue<>(
                (a, b) -> b.getValue() - a.getValue()
        );

        pq.addAll(Tokens.entrySet());

        while (!pq.isEmpty()) {
            Map.Entry<Character, Integer> entry = pq.poll();
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }

    public static void guardarFichero(String codigo, String fichero){
        try (FileWriter fw = new FileWriter(fichero)){
            fw.write(codigo);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void guardarFicheroCodificadoBinario(byte [] codigo, String fichero){
        try (FileOutputStream fos = new FileOutputStream(fichero)){
            fos.write(codigo);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static byte[] leerBinario(String nombreArchivo) {
        try (FileInputStream fis = new FileInputStream(nombreArchivo)) {
            return fis.readAllBytes();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void guardarArchivoMaestro(int caracteres, Nodo raiz, String archivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(raiz);   // guarda el mapa de códigos
            oos.writeInt(caracteres);     // guarda la longitud real en bits

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static ClavesArchivoMaestro leerArchivoMaestro(String archivo) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            Nodo raiz = (Nodo) ois.readObject();
            int longitudBits = ois.readInt();

            return new ClavesArchivoMaestro(raiz, longitudBits);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void Codificar (String archivo, String nuevo_archivo, String archivo_maestro) throws IOException {
        if(archivo==null)
            throw new IllegalArgumentException("El archivo no puede ser nulo");

        Tokens.clear();
        StringBuilder sb = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))){
            int c;
            while ((c = br.read()) != -1 ){
                char caracter = (char) c;
                Tokens.put(caracter, Tokens.getOrDefault(caracter,0) + 1);
                sb.append(caracter);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Nodo raiz = HuffmanCoding.construirHuffman(Tokens);

        String mensaje = sb.toString();
        Map<Character, String> mapaCodigos = new HashMap<>();
        HuffmanCoding.generarCodigos(raiz, "", mapaCodigos);

        byte [] mensajeCodificado = HuffmanCoding.codificarBinario(mensaje, mapaCodigos);
        guardarFicheroCodificadoBinario(mensajeCodificado,nuevo_archivo);
        guardarArchivoMaestro(mensaje.length(),raiz,archivo_maestro);

    }

    public static void Decodificar(String archivo, String nuevo_archivo, String archivoMaestro){
        ClavesArchivoMaestro clavesArchivoMaestro = leerArchivoMaestro(archivoMaestro);
        byte [] informacionCodificada = leerBinario(archivo);

        String texto =  HuffmanCoding.decodificarBinario(informacionCodificada,clavesArchivoMaestro.raiz ,clavesArchivoMaestro.longitudBits);
        guardarFichero(texto,nuevo_archivo);
    }

    private static void printUsage() {
        System.out.println("""
                Huffman Text File Compressor

                Usage:
                  java -jar build/huffman.jar <command> [options]

                Commands:
                  encode    Compress a text file into a binary file + master key
                  decode    Decompress a binary file using its master key

                Options:
                  -i, --input <file>    Input file path (required)
                  -o, --output <file>   Output file path (required)
                  -k, --key <file>      Master key file path (required)
                  -h, --help            Show this help message

                Examples:
                  java -jar build/huffman.jar encode -i input.txt -o compressed.bin -k master.key
                  java -jar build/huffman.jar decode -i compressed.bin -o restored.txt -k master.key
                """);
    }

    public static void main(String[] args) {
        if (args.length == 0 || args[0].equals("-h") || args[0].equals("--help")) {
            printUsage();
            return;
        }

        String command = args[0].toLowerCase(Locale.ROOT);
        if (!command.equals("encode") && !command.equals("decode")) {
            System.err.println("Error: unknown command '" + args[0] + "'. Expected 'encode' or 'decode'.");
            printUsage();
            System.exit(1);
        }

        String input = null;
        String output = null;
        String key = null;

        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> {
                    printUsage();
                    return;
                }
                case "-i", "--input" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Error: missing value for " + arg);
                        System.exit(1);
                    }
                    input = args[++i];
                }
                case "-o", "--output" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Error: missing value for " + arg);
                        System.exit(1);
                    }
                    output = args[++i];
                }
                case "-k", "--key" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("Error: missing value for " + arg);
                        System.exit(1);
                    }
                    key = args[++i];
                }
                default -> {
                    System.err.println("Error: unknown option '" + arg + "'");
                    printUsage();
                    System.exit(1);
                }
            }
        }

        if (input == null || output == null || key == null) {
            System.err.println("Error: --input, --output, and --key are all required.");
            printUsage();
            System.exit(1);
        }

        try {
            if (command.equals("encode")) {
                Codificar(input, output, key);
                System.out.println("Encoded '" + input + "' -> '" + output + "' (key: '" + key + "')");
            } else {
                Decodificar(input, output, key);
                System.out.println("Decoded '" + input + "' -> '" + output + "'");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
