package JFLEX;
import java.io.ByteArrayOutputStream;
import java.util.*;
public class HuffmanCoding {

    public static Nodo construirHuffman(Map<Character, Integer> frecuencias) {
        PriorityQueue<Nodo> pq = new PriorityQueue<>();

        // Crear nodos hoja
        for (Map.Entry<Character, Integer> entry : frecuencias.entrySet()) {
            pq.add(new Nodo(entry.getKey(), entry.getValue()));
        }

        // Construir árbol
        while (pq.size() > 1) {
            Nodo n1 = pq.poll();
            Nodo n2 = pq.poll();
            Nodo padre = new Nodo(n1, n2);
            pq.add(padre);
        }

        return pq.poll(); // raíz del árbol
    }

    // Generar códigos binarios

    public static void generarCodigos(Nodo nodo, String codigo, Map<Character, String> mapaCodigos) {
        if (nodo == null) return;

        if (nodo.esHoja()) {
            mapaCodigos.put(nodo.caracter, codigo);
        }

        generarCodigos(nodo.izquierda, codigo + "0", mapaCodigos);
        generarCodigos(nodo.derecha, codigo + "1", mapaCodigos);
    }

    // Codificar mensaje usando los códigos
    public static String codificar(String mensaje, Map<Character, String> mapaCodigos) {
        //codificas un string
        StringBuilder sb = new StringBuilder();
        for (char c : mensaje.toCharArray()) {
            sb.append(mapaCodigos.get(c));
        }
        return sb.toString();
    }

    public static String codificar(char mensaje, Map<Character, String> mapaCodigos) {
        //codificas un caracter
        return mapaCodigos.get(mensaje);
    }

    public static String decodificar(String mensajeCodificado, Nodo raiz) {
        StringBuilder sb = new StringBuilder();
        Nodo actual = raiz;

        for (char bit : mensajeCodificado.toCharArray()) {
            if (bit == '0') {
                actual = actual.izquierda;
            } else if (bit == '1') {
                actual = actual.derecha;
            } else {
                throw new IllegalArgumentException("Mensaje codificado contiene caracteres no binarios");
            }

            if (actual.esHoja()) {
                sb.append(actual.caracter);
                actual = raiz; // volver a la raíz
            }
        }

        return sb.toString();
    }


    public static byte[] codificarBinario(String mensaje, Map<Character, String> mapaCodigos) {
        StringBuilder bits = new StringBuilder();
        for (char c : mensaje.toCharArray()) {
            bits.append(mapaCodigos.get(c));
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int currentByte = 0;
        int bitCount = 0;

        for (int i = 0; i < bits.length(); i++) {
            currentByte = (currentByte << 1) | (bits.charAt(i) - '0');
            bitCount++;
            if (bitCount == 8) {
                baos.write(currentByte);
                currentByte = 0;
                bitCount = 0;
            }
        }

        // Si sobran bits al final, los guardamos rellenando con ceros a la derecha
        if (bitCount > 0) {
            currentByte <<= (8 - bitCount);
            baos.write(currentByte);
        }

        return baos.toByteArray();
    }

    public static String decodificarBinario(byte[] datos, Nodo raiz, int letras) {
        StringBuilder sb = new StringBuilder();
        Nodo actual = raiz;
        int bitsProcesados = 0;
        int caracteresProcesados = 0;
        for (byte b : datos) {
            for (int i = 7; i >= 0; i--) { // extraemos cada bit
                int bit = (b >> i) & 1;
                actual = (bit == 0) ? actual.izquierda : actual.derecha;
                bitsProcesados++;

                if (actual.esHoja()) {
                    sb.append(actual.caracter);
                    actual = raiz;
                    caracteresProcesados++;
                }
                if(caracteresProcesados == letras){
                    return sb.toString();
                }

            }
        }
        return sb.toString();
    }

}
