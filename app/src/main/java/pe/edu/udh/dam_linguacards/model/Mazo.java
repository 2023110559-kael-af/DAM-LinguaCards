package pe.edu.udh.dam_linguacards.model;

import java.io.Serializable;

public class Mazo implements Serializable {
    private long id;
    private String nombre;
    private String idiomaOrigen;
    private String idiomaDestino;
    private int cantidadTarjetas;

    public Mazo(long id, String nombre, String idiomaOrigen, String idiomaDestino, int cantidadTarjetas) {
        this.id = id;
        this.nombre = nombre;
        this.idiomaOrigen = idiomaOrigen;
        this.idiomaDestino = idiomaDestino;
        this.cantidadTarjetas = cantidadTarjetas;
    }

    public long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getIdiomaOrigen() { return idiomaOrigen; }
    public String getIdiomaDestino() { return idiomaDestino; }
    public int getCantidadTarjetas() { return cantidadTarjetas; }
}