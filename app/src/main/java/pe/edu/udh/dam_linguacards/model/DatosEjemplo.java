package pe.edu.udh.dam_linguacards.model;

import java.util.ArrayList;
import java.util.List;

public class DatosEjemplo {
    public static List<Mazo> obtenerMazos() {
        List<Mazo> lista = new ArrayList<>();
        lista.add(new Mazo(1, "Inglés Básico - Saludos", "Español", "Inglés", 20));
        lista.add(new Mazo(2, "Inglés - Phrasal Verbs", "Español", "Inglés", 35));
        lista.add(new Mazo(3, "Francés - Expresiones Clave", "Español", "Francés", 25));
        lista.add(new Mazo(4, "Alemán - Vocabulario Tech", "Español", "Alemán", 18));
        lista.add(new Mazo(5, "Italiano - Gastronomía", "Español", "Italiano", 30));
        return lista;
    }

    public static List<Tarjeta> obtenerTarjetasPorMazo(long mazoId){
        List<Tarjeta> lista = new ArrayList<>();
        lista.add(new Tarjeta(1, mazoId, "Water","Agua","I Drink water in DAM classes"));
        lista.add(new Tarjeta(2, mazoId, "Book","Libro","I'm reading a book"));
        lista.add(new Tarjeta(3, mazoId, "House","Casa","My house is very nice"));
        return lista;
    }}
