package ma.tp.pipeline;

/** Opérations arithmétiques simples, testées par JUnit dans le pipeline. */
public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public double divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Division par zéro");
        }
        return (double) a / b;
    }
}
