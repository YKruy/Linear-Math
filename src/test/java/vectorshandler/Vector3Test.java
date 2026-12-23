package vectorshandler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class Vector3Test {
    private static final double EPS = 1e-12;

    private static final Vector3 I = new Vector3(1, 0, 0);
    private static final Vector3 J = new Vector3(0, 1, 0);
    private static final Vector3 K = new Vector3(0, 0, 1);

    // ---------- конструктор и доступ к компонентам ----------

    @Test
    void accessorsReturnComponents() {
        Vector3 v = new Vector3(1.5, -2.5, 3.5);
        assertEquals(1.5, v.x(), 0.0);
        assertEquals(-2.5, v.y(), 0.0);
        assertEquals(3.5, v.z(), 0.0);
    }

    @Test
    @DisplayName("-0.0 нормализуется в +0.0")
    void negativeZeroIsNormalized() {
        Vector3 v = new Vector3(-0.0, -0.0, -0.0);
        assertEquals(0L, Double.doubleToRawLongBits(v.x()));
        assertEquals(0L, Double.doubleToRawLongBits(v.y()));
        assertEquals(0L, Double.doubleToRawLongBits(v.z()));
        assertEquals(new Vector3(0, 0, 0), v);
    }

    // ---------- арифметика ----------

    @ParameterizedTest(name = "({0}, {1}, {2}) + ({3}, {4}, {5}) = ({6}, {7}, {8})")
    @CsvSource({
            "1, 2, 3, 4, 5, 6, 5, 7, 9",
            "0, 0, 0, 0, 0, 0, 0, 0, 0",
            "-1, -2, -3, 1, 2, 3, 0, 0, 0"
    })
    void add(double x1, double y1, double z1, double x2, double y2, double z2,
             double ex, double ey, double ez) {
        assertEquals(new Vector3(ex, ey, ez),
                new Vector3(x1, y1, z1).add(new Vector3(x2, y2, z2)));
    }

    @ParameterizedTest(name = "({0}, {1}, {2}) - ({3}, {4}, {5}) = ({6}, {7}, {8})")
    @CsvSource({
            "5, 7, 9, 1, 2, 3, 4, 5, 6",
            "1, 1, 1, 1, 1, 1, 0, 0, 0",
            "0, 0, 0, 1, -1, 2, -1, 1, -2"
    })
    void subtract(double x1, double y1, double z1, double x2, double y2, double z2,
                  double ex, double ey, double ez) {
        assertEquals(new Vector3(ex, ey, ez),
                new Vector3(x1, y1, z1).subtract(new Vector3(x2, y2, z2)));
    }

    @ParameterizedTest(name = "({0}, {1}, {2}) * {3} = ({4}, {5}, {6})")
    @CsvSource({
            "1, 2, 3, 2, 2, 4, 6",
            "1, 2, 3, 0, 0, 0, 0",
            "1, -2, 3, -1, -1, 2, -3",
            "2, 4, -8, 0.5, 1, 2, -4"
    })
    void multiplyByScalar(double x, double y, double z, double k,
                          double ex, double ey, double ez) {
        assertEquals(new Vector3(ex, ey, ez), new Vector3(x, y, z).multiply(k));
    }

    @Test
    void operationsDoNotMutateOperands() {
        Vector3 a = new Vector3(1, 2, 3);
        Vector3 b = new Vector3(4, 5, 6);

        a.add(b);
        a.subtract(b);
        a.multiply(10);
        a.vectorProduct(b);

        assertEquals(new Vector3(1, 2, 3), a);
        assertEquals(new Vector3(4, 5, 6), b);
    }

    // ---------- длина и скалярное произведение ----------

    @ParameterizedTest(name = "|({0}, {1}, {2})| = {3}")
    @CsvSource({
            "2, 3, 6, 7",
            "-2, -3, -6, 7",
            "0, 0, 0, 0",
            "1, 0, 0, 1",
            "0, 0, -5, 5"
    })
    void length(double x, double y, double z, double expected) {
        assertEquals(expected, new Vector3(x, y, z).length(), EPS);
    }

    @ParameterizedTest(name = "({0}, {1}, {2}) . ({3}, {4}, {5}) = {6}")
    @CsvSource({
            "1, 2, 3, 4, 5, 6, 32",
            "1, 0, 0, 0, 1, 0, 0",
            "1, -2, 3, -4, 5, -6, -32",
            "0, 0, 0, 7, 8, 9, 0"
    })
    void dotProduct(double x1, double y1, double z1, double x2, double y2, double z2,
                    double expected) {
        assertEquals(expected,
                new Vector3(x1, y1, z1).dotProduct(new Vector3(x2, y2, z2)), EPS);
    }

    @Test
    void dotProductIsCommutative() {
        Vector3 a = new Vector3(1, -2, 3);
        Vector3 b = new Vector3(4, 0, -5);
        assertEquals(a.dotProduct(b), b.dotProduct(a), EPS);
    }

    // ---------- векторное произведение ----------

    @Test
    @DisplayName("Векторное произведение: известный пример (1,2,3) x (4,5,6) = (-3,6,-3)")
    void vectorProductKnownExample() {
        assertEquals(new Vector3(-3, 6, -3),
                new Vector3(1, 2, 3).vectorProduct(new Vector3(4, 5, 6)));
    }

    @Test
    @DisplayName("Орты образуют правую тройку: i x j = k, j x k = i, k x i = j")
    void vectorProductOfBasisVectors() {
        assertEquals(K, I.vectorProduct(J));
        assertEquals(I, J.vectorProduct(K));
        assertEquals(J, K.vectorProduct(I));
    }

    @Test
    @DisplayName("Векторное произведение антикоммутативно")
    void vectorProductIsAnticommutative() {
        Vector3 a = new Vector3(1, 2, 3);
        Vector3 b = new Vector3(-4, 0, 7);
        assertEquals(a.vectorProduct(b), b.vectorProduct(a).multiply(-1));
    }

    @Test
    @DisplayName("Векторное произведение вектора на себя и на коллинеарный равно нулю")
    void vectorProductOfCollinearIsZero() {
        Vector3 a = new Vector3(1, 2, 3);
        Vector3 zero = new Vector3(0, 0, 0);
        assertEquals(zero, a.vectorProduct(a));
        assertEquals(zero, a.vectorProduct(a.multiply(-3)));
        assertEquals(zero, a.vectorProduct(zero));
    }

    @Test
    @DisplayName("Результат перпендикулярен обоим множителям")
    void vectorProductIsOrthogonalToOperands() {
        Vector3 a = new Vector3(1, -2, 3);
        Vector3 b = new Vector3(4, 5, -6);
        Vector3 c = a.vectorProduct(b);
        assertEquals(0.0, c.dotProduct(a), EPS);
        assertEquals(0.0, c.dotProduct(b), EPS);
    }

    @Test
    @DisplayName("Длина результата равна площади параллелограмма |a||b|sin(phi)")
    void vectorProductLengthIsParallelogramArea() {
        // a = (2,0,0), b = (0,3,0) -> площадь 6
        assertEquals(6.0,
                new Vector3(2, 0, 0).vectorProduct(new Vector3(0, 3, 0)).length(), EPS);
    }

    // ---------- toString / equals / hashCode ----------

    @Test
    void toStringFormat() {
        assertEquals("(1.0, -2.5, 3.0)", new Vector3(1, -2.5, 3).toString());
    }

    @Test
    void equalsAndHashCodeContract() {
        Vector3 a = new Vector3(1, 2, 3);
        Vector3 same = new Vector3(1, 2, 3);

        assertEquals(a, a);
        assertEquals(a, same);
        assertEquals(same, a);
        assertEquals(a.hashCode(), same.hashCode());
        assertNotEquals(a, new Vector3(0, 2, 3));
        assertNotEquals(a, new Vector3(1, 0, 3));
        assertNotEquals(a, new Vector3(1, 2, 0));
    }

    @Test
    void equalsRejectsNullAndOtherTypes() {
        Vector3 a = new Vector3(1, 2, 3);
        assertNotEquals(null, a);
        assertNotEquals("(1.0, 2.0, 3.0)", a);
        assertNotEquals(new Vector4(1, 2, 3, 0), a);
    }

    @Test
    void nanEqualsItself() {
        assertEquals(new Vector3(Double.NaN, 0, 0), new Vector3(Double.NaN, 0, 0));
    }

    // ---------- isCloseTo ----------

    @Test
    void isCloseToWithExplicitEpsilon() {
        Vector3 a = new Vector3(1, 1, 1);
        assertTrue(a.isCloseTo(new Vector3(1.05, 0.95, 1.0), 0.1));
        assertFalse(a.isCloseTo(new Vector3(1.2, 1, 1), 0.1));
        assertFalse(a.isCloseTo(new Vector3(1, 1.2, 1), 0.1));
        assertFalse(a.isCloseTo(new Vector3(1, 1, 1.2), 0.1));
    }

    @Test
    void isCloseToBoundaryIsInclusive() {
        assertTrue(new Vector3(0, 0, 0).isCloseTo(new Vector3(0.5, -0.5, 0.5), 0.5));
    }

    @Test
    void isCloseToDefaultEpsilon() {
        Vector3 a = new Vector3(1, 1, 1);
        assertTrue(a.isCloseTo(new Vector3(1 + 1e-10, 1, 1 - 1e-10)));
        assertFalse(a.isCloseTo(new Vector3(1, 1, 1 + 1e-8)));
    }

    // ---------- default-методы VectorMath ----------

    @Test
    void divide() {
        assertEquals(new Vector3(1, 2, 3), new Vector3(2, 4, 6).divide(2));
    }

    @Test
    void divideByZeroThrows() {
        assertThrows(ArithmeticException.class, () -> new Vector3(1, 1, 1).divide(0));
    }

    @Test
    void normalize() {
        Vector3 n = new Vector3(2, 3, 6).normalize();
        assertTrue(n.isCloseTo(new Vector3(2.0 / 7, 3.0 / 7, 6.0 / 7), 1e-12));
        assertEquals(1.0, n.length(), 1e-12);
    }

    @Test
    void normalizeZeroVectorThrows() {
        assertThrows(ArithmeticException.class, () -> new Vector3(0, 0, 0).normalize());
    }
}
