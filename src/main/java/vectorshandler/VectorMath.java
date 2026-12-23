package vectorshandler;

public interface VectorMath<T extends VectorMath<T>> {
    T add(T v);

    T subtract(T v);

    T multiply(double lambda);

    default T divide(double lambda) {
        if (lambda == 0) throw new ArithmeticException("Division by zero");
        return multiply(1.0 / lambda);
    }

    double length();

    default T normalize() {
        double len = length();
        if (len == 0) throw new ArithmeticException("Cannot normalize zero vector");
        return divide(len);
    }

    double dotProduct(T v);

    boolean isCloseTo(T v, double eps);

    default boolean isCloseTo(T v) {
        return isCloseTo(v, 1e-9);
    }
}