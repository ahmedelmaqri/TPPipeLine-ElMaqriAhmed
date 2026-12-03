package ma.tp.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    @Test
    void addition() {
        assertEquals(42, calc.add(12, 30));
    }

    @Test
    void soustraction() {
        assertEquals(42, calc.subtract(50, 8));
    }

    @Test
    void multiplication() {
        assertEquals(42, calc.multiply(6, 7));
    }

    @Test
    void division() {
        assertEquals(42.0, calc.divide(84, 2));
    }

    @Test
    void divisionParZeroLeveUneException() {
        assertThrows(ArithmeticException.class, () -> calc.divide(1, 0));
    }
}
