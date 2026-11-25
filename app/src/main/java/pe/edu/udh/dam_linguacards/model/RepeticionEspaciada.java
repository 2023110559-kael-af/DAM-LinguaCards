package pe.edu.udh.dam_linguacards.model;

/**
 * Logica de negocio del algoritmo SuperMemo SM-2.
 * Calcula el nuevo factor de facilidad y proximo intervalo segun la calificacion.
 */
public final class RepeticionEspaciada {

    private RepeticionEspaciada() {}

    /**
     * Calcula el factor de facilidad (EF) segun la formula oficial SM-2:
     * EF' = EF + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
     * Minimo EF permitido: 1.3
     */
    public static double calcularFactorFacilidad(double ffActual, int calidad) {
        int diff = 5 - calidad;
        double nuevoFF = ffActual + 0.1 - (diff * (0.08 + (diff * 0.02)));
        if (nuevoFF < 1.3) {
            nuevoFF = 1.3;
        }
        return Math.round(nuevoFF * 100.0) / 100.0;
    }

    /**
     * Calcula el proximo intervalo en dias segun las repeticiones previas:
     * Repeticion 1 -> 1 dia
     * Repeticion 2 -> 6 dias
     * Repeticion n -> intervalo previo * EF
     */
    public static int calcularProximoIntervalo(int repeticiones, int intervaloPrevio, double factorFacilidad) {
        if (repeticiones <= 1) {
            return 1;
        } else if (repeticiones == 2) {
            return 6;
        } else {
            return (int) Math.round(intervaloPrevio * factorFacilidad);
        }
    }
}
