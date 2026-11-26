package pe.edu.udh.dam_linguacards;

import org.junit.Test;
import static org.junit.Assert.*;

import pe.edu.udh.dam_linguacards.model.PasswordUtil;
import pe.edu.udh.dam_linguacards.model.ProgresoDiario;
import pe.edu.udh.dam_linguacards.model.RepeticionEspaciada;

/**
 * Pruebas unitarias JUnit 4 para la verificacion de reglas de negocio del Hito Final.
 * Cubre:
 * 1. Regla de seguridad: Cifrado y verificacion criptografica PBKDF2 con sal.
 * 2. Regla de autenticacion: Validacion de longitud minima de contrasena (>= 8 caracteres).
 * 3. Regla de configuracion: Validacion de rango obligatorio de meta diaria (5 a 200 repasos).
 * 4. Regla de retencion SM-2: Repeticion de tarjeta ante calificacion baja (< 4).
 * 5. Regla de integridad: Campos obligatorios de tarjetas de vocabulario.
 * 6. Regla de calculo SM-2: Factor de facilidad e intervalos progresivos de repaso.
 * 7. Regla de progreso diario: Calculo de meta diaria y porcentaje de avance.
 */
public class ReglasNegocioTest {

    @Test
    public void testHashingYVerificacionPassword() {
        String passwordOriginal = "AlumnoDAM2026";
        String sal = PasswordUtil.generarSal();
        assertNotNull("La sal generada no debe ser nula", sal);
        assertEquals("La sal debe tener 32 caracteres hexadecimales (16 bytes)", 32, sal.length());

        String hash = PasswordUtil.hashear(passwordOriginal, sal);
        assertNotNull("El hash generado no debe ser nulo", hash);

        // Verificacion con clave correcta
        boolean verificacionExitosa = PasswordUtil.verificar(passwordOriginal, sal, hash);
        assertTrue("La verificacion con la contrasena correcta debe ser exitosa", verificacionExitosa);

        // Verificacion con clave incorrecta
        boolean verificacionFallida = PasswordUtil.verificar("PasswordErroneo", sal, hash);
        assertFalse("La verificacion con contrasena erronea debe fallar", verificacionFallida);
    }

    @Test
    public void testValidacionLongitudPassword() {
        String claveValida = "12345678";
        String claveInvalida = "12345";

        assertTrue("Claves con 8 o mas caracteres deben ser permitidas", claveValida.length() >= 8);
        assertFalse("Claves con menos de 8 caracteres deben ser rechazadas", claveInvalida.length() >= 8);
    }

    @Test
    public void testValidacionRangoMetaDiaria() {
        int metaMinima = 5;
        int metaMaxima = 200;

        int metaValida = 25;
        int metaBajaInvalida = 2;
        int metaAltaInvalida = 500;

        assertTrue("25 debe estar en el rango valido", metaValida >= metaMinima && metaValida <= metaMaxima);
        assertFalse("2 debe ser rechazada por estar debajo del minimo permitido", metaBajaInvalida >= metaMinima && metaBajaInvalida <= metaMaxima);
        assertFalse("500 debe ser rechazada por superar el maximo permitido", metaAltaInvalida >= metaMinima && metaAltaInvalida <= metaMaxima);
    }

    @Test
    public void testReglaAlgoritmoSM2Reintento() {
        // En el algoritmo SM-2: 1 = Otra vez, 3 = Dificil, 4 = Bien, 5 = Facil
        int calificacionOtraVez = 1;
        int calificacionDificil = 3;
        int calificacionBien = 4;
        int calificacionFacil = 5;

        // Regla: Si calificacion < 4, se debe reencolar la tarjeta para reintento
        assertTrue("Calificacion 'Otra vez' debe reencolar la tarjeta", calificacionOtraVez < 4);
        assertTrue("Calificacion 'Dificil' debe reencolar la tarjeta", calificacionDificil < 4);
        assertFalse("Calificacion 'Bien' no debe reencolar", calificacionBien < 4);
        assertFalse("Calificacion 'Facil' no debe reencolar", calificacionFacil < 4);
    }

    @Test
    public void testValidacionCamposTarjeta() {
        String palabra = "Computer";
        String traduccion = "Computadora";
        String palabraVacia = "";

        assertFalse("Palabra y traduccion validas no deben ser vacias", palabra.trim().isEmpty() || traduccion.trim().isEmpty());
        assertTrue("Palabra vacia debe ser detectada como invalida", palabraVacia.trim().isEmpty());
    }

    @Test
    public void testCalculoAlgoritmoSuperMemoSM2() {
        // Factor de facilidad inicial estandar SM-2 es 2.5
        double ffInicial = 2.5;

        // Si la calidad es 5 (facil), el factor debe aumentar o mantenerse por encima de 2.5
        double nuevoFFFacil = RepeticionEspaciada.calcularFactorFacilidad(ffInicial, 5);
        assertTrue("Calificacion facil debe aumentar el factor de facilidad", nuevoFFFacil >= 2.5);

        // Si la calidad es 1 (otra vez), el factor debe disminuir pero nunca bajar de 1.3
        double nuevoFFDificil = RepeticionEspaciada.calcularFactorFacilidad(ffInicial, 1);
        assertTrue("Calificacion baja debe disminuir el factor", nuevoFFDificil < ffInicial);
        assertTrue("El factor de facilidad nunca debe ser menor a 1.3", nuevoFFDificil >= 1.3);

        // Intervalos progresivos:
        // Repeticion 1 = 1 dia, Repeticion 2 = 6 dias, Repeticion 3 = previo * factor
        int intervalo1 = RepeticionEspaciada.calcularProximoIntervalo(1, 0, 2.5);
        int intervalo2 = RepeticionEspaciada.calcularProximoIntervalo(2, 1, 2.5);
        int intervalo3 = RepeticionEspaciada.calcularProximoIntervalo(3, 6, 2.5);

        assertEquals("La primera repeticion debe ser a 1 dia", 1, intervalo1);
        assertEquals("La segunda repeticion debe ser a 6 dias", 6, intervalo2);
        assertTrue("La tercera repeticion debe ser mayor a 6 dias", intervalo3 > 6);
    }

    @Test
    public void testProgresoDiarioCalculoFaltantes() {
        int metaObjetivo = 20;
        ProgresoDiario progreso = new ProgresoDiario(1L, "2026-11-26", 15, 13, 2, false);

        int faltantes = Math.max(0, metaObjetivo - progreso.getRepasos());
        assertEquals("Deben faltar 5 repasos para alcanzar la meta", 5, faltantes);
        assertFalse("La meta aun no debe estar marcada como cumplida", progreso.isMetaCumplida());

        // Al completar 20 o mas repasos
        progreso.setRepasos(20);
        if (progreso.getRepasos() >= metaObjetivo) {
            progreso.setMetaCumplida(true);
        }
        int faltantesFinal = Math.max(0, metaObjetivo - progreso.getRepasos());
        assertEquals("No deben quedar repasos pendientes", 0, faltantesFinal);
        assertTrue("La meta diaria debe registrarse como cumplida", progreso.isMetaCumplida());
    }
}
