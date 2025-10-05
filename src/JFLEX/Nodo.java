package JFLEX;
import java.io.Serializable;

public class Nodo implements Comparable<Nodo>, Serializable {
    private static final long serialVersionUID = 1L;
    char caracter;
    int frecuencia;
    Nodo izquierda, derecha;

    public Nodo(char caracter, int frecuencia) {
        this.caracter = caracter;
        this.frecuencia = frecuencia;
    }

    public Nodo(Nodo izquierda, Nodo derecha) {
        this.caracter = '\0'; // nodo interno
        this.frecuencia = izquierda.frecuencia + derecha.frecuencia;
        this.izquierda = izquierda;
        this.derecha = derecha;
    }

    public boolean esHoja(){
        return izquierda==null && derecha==null;
    }

    @Override
    public int compareTo(Nodo o) {
        return this.frecuencia - o.frecuencia;
    }
}
