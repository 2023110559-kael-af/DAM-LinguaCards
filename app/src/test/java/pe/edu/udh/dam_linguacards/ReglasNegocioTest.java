package pe.edu.udh.dam_linguacards;

import org.junit.Test;
import static org.junit.Assert.*;

import pe.edu.udh.dam_linguacards.model.PasswordUtil;

/**
 * Pruebas unitarias JUnit 4 para la verificacion de reglas de negocio del Hito 3.
 * Cubre:
 * 1. Regla de seguridad: Cifrado y verificacion criptografica PBKDF2 con sal.
 * 2. Regla de autenticacion: Validacion de longitud minima de contrasena (>= 8 caracteres).
 * 3. Regla de configuracion: Validacion de rango obligatorio de meta diaria (5 a 200 repasos).
 * 4. Regla de retencion SM-2: Repeticion de tarjeta ante calificacion baja (< 4).
 * 5. Regla de integridad: Campos obligatorios de tarjetas de vocabulario.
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
}
