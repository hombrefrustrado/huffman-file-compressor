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

    public static void main(String[] args) throws IOException {
        Codificar("./src/FicherosDePrueba/sample-2mb-text-file.txt","nuevo_archivo.txt","archivo_maestro.txt");
        Decodificar("nuevo_archivo.txt","nuevo_archivo2.txt","archivo_maestro.txt");
    }
}
