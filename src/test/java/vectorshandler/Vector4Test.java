package vectorshandler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class Vector4Test {
    private static final double EPS = 1e-12;

    // ---------- конструктор и доступ к компонентам ----------

    @Test
    void accessorsReturnComponents() {
        Vector4 v = new Vector4(1.5, -2.5, 3.5, -4.5);
        assertEquals(1.5, v.x(), 0.0);
        assertEquals(-2.5, v.y(), 0.0);
        assertEquals(3.5, v.z(), 0.0);
        assertEquals(-4.5, v.w(), 0.0);
    }

    @Test
    @DisplayName("-0.0 нормализуется в +0.0")
    void negativeZeroIsNormalized() {
        Vector4 v = new Vector4(-0.0, -0.0, -0.0, -0.0);
        assertEquals(0L, Double.doubleToRawLongBits(v.x()));
        assertEquals(0L, Double.doubleToRawLongBits(v.y()));
        assertEquals(0L, Double.doubleToRawLongBits(v.z()));
        assertEquals(0L, Double.doubleToRawLongBits(v.w()));
        assertEquals(new Vector4(0, 0, 0, 0), v);
    }

    // ---------- арифметика ----------

    @ParameterizedTest(name = "({0}, {1}, {2}, {3}) + ({4}, {5}, {6}, {7}) = ({8}, {9}, {10}, {11})")
    @CsvSource({
            "1, 2, 3, 4, 5, 6, 7, 8, 6, 8, 10, 12",
            "0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0",
            "-1, -2, -3, -4, 1, 2, 3, 4, 0, 0, 0, 0"
    })
    void add(double x1, double y1, double z1, double w1,
             double x2, double y2, double z2, double w2,
             double ex, double ey, double ez, double ew) {
        assertEquals(new Vector4(ex, ey, ez, ew),
                new Vector4(x1, y1, z1, w1).add(new Vector4(x2, y2, z2, w2)));
    }

    @ParameterizedTest(name = "({0}, {1}, {2}, {3}) - ({4}, {5}, {6}, {7}) = ({8}, {9}, {10}, {11})")
    @CsvSource({
            "5, 6, 7, 8, 1, 2, 3, 4, 4, 4, 4, 4",
            "1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0",
            "0, 0, 0, 0, 1, -1, 2, -2, -1, 1, -2, 2"
    })
    void subtract(double x1, double y1, double z1, double w1,
                  double x2, double y2, double z2, double w2,
                  double ex, double ey, double ez, double ew) {
        assertEquals(new Vector4(ex, ey, ez, ew),
                new Vector4(x1, y1, z1, w1).subtract(new Vector4(x2, y2, z2, w2)));
    }

    @ParameterizedTest(name = "({0}, {1}, {2}, {3}) * {4} = ({5}, {6}, {7}, {8})")
    @CsvSource({
            "1, 2, 3, 4, 2, 2, 4, 6, 8",
            "1, 2, 3, 4, 0, 0, 0, 0, 0",
            "1, -2, 3, -4, -1, -1, 2, -3, 4",
            "2, 4, -8, 6, 0.5, 1, 2, -4, 3"
    })
    void multiplyByScalar(double x, double y, double z, double w, double k,
                          double ex, double ey, double ez, double ew) {
        assertEquals(new Vector4(ex, ey, ez, ew), new Vector4(x, y, z, w).multiply(k));
    }

    @Test
    void operationsDoNotMutateOperands() {
        Vector4 a = new Vector4(1, 2, 3, 4);
        Vector4 b = new Vector4(5, 6, 7, 8);

        a.add(b);
        a.subtract(b);
        a.multiply(10);

        assertEquals(new Vector4(1, 2, 3, 4), a);
        assertEquals(new Vector4(5, 6, 7, 8), b);
    }

    // ---------- длина и скалярное произведение ----------

    @ParameterizedTest(name = "|({0}, {1}, {2}, {3})| = {4}")
    @CsvSource({
            "1, 1, 1, 1, 2",
            "2, 4, 4, 0, 6",
            "-1, -1, -1, -1, 2",
            "0, 0, 0, 0, 0",
            "0, 0, 0, -3, 3"
    })
    void length(double x, double y, double z, double w, double expected) {
        assertEquals(expected, new Vector4(x, y, z, w).length(), EPS);
    }

    @ParameterizedTest(name = "({0}, {1}, {2}, {3}) . ({4}, {5}, {6}, {7}) = {8}")
    @CsvSource({
            "1, 2, 3, 4, 5, 6, 7, 8, 70",
            "1, 0, 0, 0, 0, 1, 0, 0, 0",
            "1, -2, 3, -4, -5, 6, -7, 8, -70",
            "0, 0, 0, 0, 1, 2, 3, 4, 0"
    })
    void dotProduct(double x1, double y1, double z1, double w1,
                    double x2, double y2, double z2, double w2, double expected) {
        assertEquals(expected,
                new Vector4(x1, y1, z1, w1).dotProduct(new Vector4(x2, y2, z2, w2)), EPS);
    }

    @Test
    void dotProductWithSelfIsSquaredLength() {
        Vector4 v = new Vector4(1, -2, 3, -4);
        assertEquals(30.0, v.dotProduct(v), EPS);
        assertEquals(v.length() * v.length(), v.dotProduct(v), 1e-9);
    }

    // ---------- toString / equals / hashCode ----------

    @Test
    void toStringFormat() {
        assertEquals("(1.0, -2.5, 3.0, 0.0)", new Vector4(1, -2.5, 3, 0).toString());
    }

    @Test
    void equalsAndHashCodeContract() {
        Vector4 a = new Vector4(1, 2, 3, 4);
        Vector4 same = new Vector4(1, 2, 3, 4);

        assertEquals(a, a);
        assertEquals(a, same);
        assertEquals(same, a);
        assertEquals(a.hashCode(), same.hashCode());
        assertNotEquals(a, new Vector4(0, 2, 3, 4));
        assertNotEquals(a, new Vector4(1, 0, 3, 4));
        assertNotEquals(a, new Vector4(1, 2, 0, 4));
        assertNotEquals(a, new Vector4(1, 2, 3, 0));
    }

    @Test
    void equalsRejectsNullAndOtherTypes() {
        Vector4 a = new Vector4(1, 2, 3, 4);
        assertNotEquals(null, a);
        assertNotEquals("(1.0, 2.0, 3.0, 4.0)", a);
        assertNotEquals(new Vector3(1, 2, 3), a);
    }

    @Test
    void nanEqualsItself() {
        assertEquals(new Vector4(0, 0, 0, Double.NaN), new Vector4(0, 0, 0, Double.NaN));
    }

    // ---------- isCloseTo ----------

    @Test
    void isCloseToWithExplicitEpsilon() {
        Vector4 a = new Vector4(1, 1, 1, 1);
        assertTrue(a.isCloseTo(new Vector4(1.05, 0.95, 1.0, 1.02), 0.1));
        assertFalse(a.isCloseTo(new Vector4(1.2, 1, 1, 1), 0.1));
        assertFalse(a.isCloseTo(new Vector4(1, 1.2, 1, 1), 0.1));
        assertFalse(a.isCloseTo(new Vector4(1, 1, 1.2, 1), 0.1));
        assertFalse(a.isCloseTo(new Vector4(1, 1, 1, 1.2), 0.1));
    }

    @Test
    void isCloseToBoundaryIsInclusive() {
        assertTrue(new Vector4(0, 0, 0, 0).isCloseTo(new Vector4(0.5, -0.5, 0.5, -0.5), 0.5));
    }

    @Test
    void isCloseToDefaultEpsilon() {
        Vector4 a = new Vector4(1, 1, 1, 1);
        assertTrue(a.isCloseTo(new Vector4(1 + 1e-10, 1, 1, 1 - 1e-10)));
        assertFalse(a.isCloseTo(new Vector4(1, 1, 1, 1 + 1e-8)));
    }

    // ---------- default-методы VectorMath ----------

    @Test
    void divide() {
        assertEquals(new Vector4(1, 2, 3, 4), new Vector4(2, 4, 6, 8).divide(2));
    }

    @Test
    void divideByZeroThrows() {
        assertThrows(ArithmeticException.class, () -> new Vector4(1, 1, 1, 1).divide(0));
    }

    @Test
    void normalize() {
        Vector4 n = new Vector4(1, 1, 1, 1).normalize();
        assertTrue(n.isCloseTo(new Vector4(0.5, 0.5, 0.5, 0.5), 1e-12));
        assertEquals(1.0, n.length(), 1e-12);
    }

    @Test
    void normalizeZeroVectorThrows() {
        assertThrows(ArithmeticException.class, () -> new Vector4(0, 0, 0, 0).normalize());
    }
}
