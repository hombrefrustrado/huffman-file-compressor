import JFLEX.Nodo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Test {
    public static void main(String[] args) {
        String linea = "esto es una linea con contenido y algo más, no se";
        Nodo nodo = new Nodo('a',14);
        Nodo nodo1 = new Nodo('b',10);

        System.out.println(nodo.compareTo(nodo1));

        String contenido = null;
        try {
            contenido = Files.readString(Path.of("./src/FicherosDePrueba/a.txt"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println(contenido);
    }
}
