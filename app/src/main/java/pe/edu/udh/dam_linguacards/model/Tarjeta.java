package pe.edu.udh.dam_linguacards.model;

import java.io.Serializable;

public class Tarjeta implements Serializable {
        private long id;
    private long mazoId;
    private String palabra;
    private String traduccion;
    private String ejemplo;

    public Tarjeta(long id, long mazoId, String palabra, String traduccion, String ejemplo){
        this.id = id;
        this.mazoId = mazoId;
        this.palabra = palabra;
        this.traduccion = traduccion;
        this.ejemplo = ejemplo;
    }

    public long getMazoId() {
        return mazoId;
    }

    public long getId() {
        return id;
    }

    public String getPalabra() {
        return palabra;
    }

    public String getTraduccion() {
        return traduccion;
    }

    public String getEjemplo() {
        return ejemplo;
    }
}
