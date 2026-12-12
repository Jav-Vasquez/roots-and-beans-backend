package cl.rootsandbeans.api.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RunValidatorTest {

    @Test
    void aceptaRunValidoConOSinPuntos() {
        assertTrue(RunValidator.isValid("20123456-5"));
        assertTrue(RunValidator.isValid("20.123.456-5"));
        assertTrue(RunValidator.isValid("11111111-1"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrectoYFormatoMalo() {
        assertFalse(RunValidator.isValid("20123456-1"));
        assertFalse(RunValidator.isValid("abc"));
        assertFalse(RunValidator.isValid(null));
    }

    @Test
    void normalizaElRun() {
        assertEquals("20123456-5", RunValidator.normalize("20.123.456-5"));
        assertEquals("12345678-K", RunValidator.normalize("12345678k"));
    }
}
