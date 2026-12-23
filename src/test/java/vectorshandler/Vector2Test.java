package vectorshandler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class Vector2Test {
    private static final double EPS = 1e-12;

    // ---------- конструктор и доступ к компонентам ----------

    @Test
    @DisplayName("Компоненты возвращаются как были переданы")
    void accessorsReturnComponents() {
        Vector2 v = new Vector2(1.5, -2.5);
        assertEquals(1.5, v.x(), 0.0);
        assertEquals(-2.5, v.y(), 0.0);
    }

    @Test
    @DisplayName("-0.0 нормализуется в +0.0")
    void negativeZeroIsNormalized() {
        Vector2 v = new Vector2(-0.0, -0.0);
        assertEquals(0L, Double.doubleToRawLongBits(v.x()));
        assertEquals(0L, Double.doubleToRawLongBits(v.y()));
        assertEquals(new Vector2(0, 0), v);
        assertEquals("(0.0, 0.0)", v.toString());
    }

    // ---------- арифметика ----------

    @ParameterizedTest(name = "({0}, {1}) + ({2}, {3}) = ({4}, {5})")
    @CsvSource({
            "1, 2, 3, 4, 4, 6",
            "0, 0, 0, 0, 0, 0",
            "-1, -2, 1, 2, 0, 0",
            "1.5, 2.5, 0.5, 0.5, 2, 3"
    })
    void add(double x1, double y1, double x2, double y2, double ex, double ey) {
        assertEquals(new Vector2(ex, ey), new Vector2(x1, y1).add(new Vector2(x2, y2)));
    }

    @ParameterizedTest(name = "({0}, {1}) - ({2}, {3}) = ({4}, {5})")
    @CsvSource({
            "5, 7, 3, 4, 2, 3",
            "1, 1, 1, 1, 0, 0",
            "0, 0, 1, -1, -1, 1"
    })
    void subtract(double x1, double y1, double x2, double y2, double ex, double ey) {
        assertEquals(new Vector2(ex, ey), new Vector2(x1, y1).subtract(new Vector2(x2, y2)));
    }

    @ParameterizedTest(name = "({0}, {1}) * {2} = ({3}, {4})")
    @CsvSource({
            "1, 2, 3, 3, 6",
            "1, 2, 0, 0, 0",
            "1, 2, -1, -1, -2",
            "2, -4, 0.5, 1, -2"
    })
    void multiplyByScalar(double x, double y, double k, double ex, double ey) {
        assertEquals(new Vector2(ex, ey), new Vector2(x, y).multiply(k));
    }

    @Test
    @DisplayName("Операции не изменяют исходные векторы")
    void operationsDoNotMutateOperands() {
        Vector2 a = new Vector2(1, 2);
        Vector2 b = new Vector2(3, 4);

        Vector2 sum = a.add(b);
        a.subtract(b);
        a.multiply(10);

        assertNotSame(a, sum);
        assertEquals(new Vector2(1, 2), a);
        assertEquals(new Vector2(3, 4), b);
    }

    @Test
    @DisplayName("Сложение коммутативно, вычитание антикоммутативно")
    void addCommutesSubtractAnticommutes() {
        Vector2 a = new Vector2(1, 2);
        Vector2 b = new Vector2(-3, 7);
        assertEquals(a.add(b), b.add(a));
        assertEquals(a.subtract(b), b.subtract(a).multiply(-1));
    }

    // ---------- длина и скалярное произведение ----------

    @ParameterizedTest(name = "|({0}, {1})| = {2}")
    @CsvSource({
            "3, 4, 5",
            "-3, -4, 5",
            "0, 0, 0",
            "1, 0, 1",
            "0, -2, 2"
    })
    void length(double x, double y, double expected) {
        assertEquals(expected, new Vector2(x, y).length(), EPS);
    }

    @ParameterizedTest(name = "({0}, {1}) . ({2}, {3}) = {4}")
    @CsvSource({
            "1, 2, 3, 4, 11",
            "1, 0, 0, 1, 0",
            "-1, 2, 3, -4, -11",
            "0, 0, 5, 5, 0"
    })
    void dotProduct(double x1, double y1, double x2, double y2, double expected) {
        assertEquals(expected, new Vector2(x1, y1).dotProduct(new Vector2(x2, y2)), EPS);
    }

    @Test
    @DisplayName("Скалярное произведение вектора на себя равно квадрату длины")
    void dotProductWithSelfIsSquaredLength() {
        Vector2 v = new Vector2(3, -4);
        assertEquals(v.length() * v.length(), v.dotProduct(v), 1e-9);
    }

    // ---------- toString / equals / hashCode ----------

    @Test
    void toStringFormat() {
        assertEquals("(1.0, -2.5)", new Vector2(1, -2.5).toString());
    }

    @Test
    void equalsAndHashCodeContract() {
        Vector2 a = new Vector2(1, 2);
        Vector2 same = new Vector2(1, 2);
        Vector2 other = new Vector2(1, 3);

        assertEquals(a, a);
        assertEquals(a, same);
        assertEquals(same, a);
        assertEquals(a.hashCode(), same.hashCode());
        assertNotEquals(a, other);
        assertNotEquals(new Vector2(2, 2), a);
    }

    @Test
    void equalsRejectsNullAndOtherTypes() {
        Vector2 a = new Vector2(1, 2);
        assertNotEquals(null, a);
        assertNotEquals("(1.0, 2.0)", a);
        assertNotEquals(new Vector3(1, 2, 0), a);
    }

    @Test
    @DisplayName("NaN равен самому себе (используется Double.compare)")
    void nanEqualsItself() {
        Vector2 a = new Vector2(Double.NaN, 1);
        Vector2 b = new Vector2(Double.NaN, 1);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    // ---------- isCloseTo ----------

    @Test
    void isCloseToWithExplicitEpsilon() {
        Vector2 a = new Vector2(1, 1);
        assertTrue(a.isCloseTo(new Vector2(1.05, 0.95), 0.1));
        assertFalse(a.isCloseTo(new Vector2(1.2, 1), 0.1));
        assertFalse(a.isCloseTo(new Vector2(1, 0.8), 0.1));
    }

    @Test
    @DisplayName("Граница допуска включается (<=)")
    void isCloseToBoundaryIsInclusive() {
        assertTrue(new Vector2(0, 0).isCloseTo(new Vector2(0.5, -0.5), 0.5));
    }

    @Test
    @DisplayName("isCloseTo без eps использует допуск 1e-9")
    void isCloseToDefaultEpsilon() {
        Vector2 a = new Vector2(1, 1);
        assertTrue(a.isCloseTo(new Vector2(1 + 1e-10, 1 - 1e-10)));
        assertFalse(a.isCloseTo(new Vector2(1 + 1e-8, 1)));
        assertTrue(a.isCloseTo(a));
    }

    // ---------- default-методы VectorMath ----------

    @Test
    void divide() {
        assertEquals(new Vector2(1, 2), new Vector2(2, 4).divide(2));
        assertEquals(new Vector2(-1, -2), new Vector2(2, 4).divide(-2));
    }

    @Test
    void divideByZeroThrows() {
        ArithmeticException e = assertThrows(ArithmeticException.class,
                () -> new Vector2(1, 1).divide(0));
        assertEquals("Division by zero", e.getMessage());
    }

    @Test
    void divideByNegativeZeroThrows() {
        assertThrows(ArithmeticException.class, () -> new Vector2(1, 1).divide(-0.0));
    }

    @Test
    void normalize() {
        Vector2 n = new Vector2(3, 4).normalize();
        assertTrue(n.isCloseTo(new Vector2(0.6, 0.8), 1e-12));
        assertEquals(1.0, n.length(), 1e-12);
    }

    @Test
    void normalizeKeepsDirection() {
        Vector2 v = new Vector2(-5, 12);
        Vector2 n = v.normalize();
        assertTrue(n.multiply(v.length()).isCloseTo(v, 1e-12));
    }

    @Test
    void normalizeZeroVectorThrows() {
        ArithmeticException e = assertThrows(ArithmeticException.class,
                () -> new Vector2(0, 0).normalize());
        assertEquals("Cannot normalize zero vector", e.getMessage());
    }
}
