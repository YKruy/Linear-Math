package matrixhandler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import vectorshandler.Vector3;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class Matrix3Test {
    private static final double EPS = 1e-9;

    private static Matrix3 a() {
        return new Matrix3(7, 3, 8,
                12, 0, 2,
                4, 5, 5);
    }

    private static Matrix3 b() {
        return new Matrix3(1, 2, 3,
                4, 5, 6,
                7, 8, 10);
    }

    // ---------- конструкторы ----------

    @Test
    @DisplayName("Конструктор из 9 чисел заполняет матрицу по строкам")
    void nineArgumentConstructorFillsRowByRow() {
        Matrix3 m = new Matrix3(1, 2, 3, 4, 5, 6, 7, 8, 9);
        double expected = 1;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(expected++, m.get(i, j), 0.0);
            }
        }
    }

    @Test
    void arrayConstructorProducesSameMatrixAsNineArgumentOne() {
        Matrix3 fromArray = new Matrix3(new double[][]{{7, 3, 8}, {12, 0, 2}, {4, 5, 5}});
        assertEquals(a(), fromArray);
    }

    @Test
    @DisplayName("Конструктор копирует массив: изменение исходного не влияет на матрицу")
    void arrayConstructorMakesDefensiveCopy() {
        double[][] source = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        Matrix3 m = new Matrix3(source);

        source[0][0] = 100;
        source[2] = new double[]{0, 0, 0};

        assertEquals(1.0, m.get(0, 0), 0.0);
        assertEquals(7.0, m.get(2, 0), 0.0);
    }

    @Test
    void arrayConstructorRejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Matrix3((double[][]) null));
        assertEquals("Matrix data cannot be null", e.getMessage());
    }

    @Test
    void arrayConstructorRejectsNullRow() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Matrix3(new double[][]{{1, 2, 3}, null, {7, 8, 9}}));
        assertEquals("Matrix row cannot be null", e.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidShapes")
    void arrayConstructorRejectsWrongShape(String description, double[][] data) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Matrix3(data));
        assertEquals("Matrix must be 3x3", e.getMessage());
    }

    static Stream<Arguments> invalidShapes() {
        return Stream.of(
                Arguments.of("пустой массив", new double[0][0]),
                Arguments.of("2 строки", new double[][]{{1, 2, 3}, {4, 5, 6}}),
                Arguments.of("4 строки", new double[4][3]),
                Arguments.of("строка длиной 2", new double[][]{{1, 2, 3}, {4, 5}, {7, 8, 9}}),
                Arguments.of("строка длиной 4", new double[][]{{1, 2, 3}, {4, 5, 6, 0}, {7, 8, 9}}),
                Arguments.of("матрица 4x4", new double[4][4])
        );
    }

    // ---------- константы ----------

    @Test
    void zeroConstantContainsOnlyZeros() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(0.0, Matrix3.ZERO.get(i, j), 0.0);
            }
        }
    }

    @Test
    void identityConstantHasOnesOnDiagonal() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(i == j ? 1.0 : 0.0, Matrix3.IDENTITY.get(i, j), 0.0);
            }
        }
    }

    @Test
    @DisplayName("Константы нельзя испортить через get(i)")
    void constantsCannotBeCorruptedThroughRowAccessor() {
        Matrix3.IDENTITY.get(0)[0] = 42;
        Matrix3.ZERO.get(1)[1] = 42;

        assertEquals(1.0, Matrix3.IDENTITY.get(0, 0), 0.0);
        assertEquals(0.0, Matrix3.ZERO.get(1, 1), 0.0);
    }

    // ---------- доступ к элементам ----------

    @Test
    void getRowReturnsRow() {
        assertArrayEquals(new double[]{12, 0, 2}, a().get(1), 0.0);
    }

    @Test
    @DisplayName("get(i) возвращает копию строки")
    void getRowReturnsCopy() {
        Matrix3 m = a();
        m.get(0)[0] = -1;
        assertEquals(7.0, m.get(0, 0), 0.0);
    }

    @Test
    void getElement() {
        assertEquals(8.0, a().get(0, 2), 0.0);
        assertEquals(4.0, a().get(2, 0), 0.0);
    }

    @ParameterizedTest(name = "get({0}, {1}) вне границ")
    @MethodSource("outOfRangeIndices")
    void getElementOutOfBoundsThrows(int i, int j) {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> a().get(i, j));
    }

    static Stream<Arguments> outOfRangeIndices() {
        return Stream.of(
                Arguments.of(-1, 0), Arguments.of(3, 0),
                Arguments.of(0, -1), Arguments.of(0, 3)
        );
    }

    @Test
    void getRowOutOfBoundsThrows() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> a().get(3));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> a().get(-1));
    }

    // ---------- сложение, вычитание ----------

    @Test
    void add() {
        assertEquals(new Matrix3(8, 5, 11, 16, 5, 8, 11, 13, 15), a().add(b()));
    }

    @Test
    void addIsCommutative() {
        assertEquals(a().add(b()), b().add(a()));
    }

    @Test
    void addZeroIsNeutral() {
        assertEquals(a(), a().add(Matrix3.ZERO));
    }

    @Test
    void subtract() {
        assertEquals(new Matrix3(6, 1, 5, 8, -5, -4, -3, -3, -5), a().subtract(b()));
    }

    @Test
    void subtractSelfGivesZero() {
        assertEquals(Matrix3.ZERO, a().subtract(a()));
    }

    @Test
    void addAndSubtractRejectNull() {
        assertEquals("Matrix cannot be null",
                assertThrows(NullPointerException.class, () -> a().add(null)).getMessage());
        assertEquals("Matrix cannot be null",
                assertThrows(NullPointerException.class, () -> a().subtract(null)).getMessage());
    }

    // ---------- умножение на число ----------

    @ParameterizedTest(name = "A * {0}")
    @MethodSource("scalars")
    void multiplyByScalar(double k) {
        Matrix3 result = a().multiply(k);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(a().get(i, j) * k, result.get(i, j), EPS);
            }
        }
    }

    static Stream<Arguments> scalars() {
        return Stream.of(Arguments.of(0.0), Arguments.of(1.0), Arguments.of(-1.0),
                Arguments.of(2.0), Arguments.of(0.5));
    }

    @Test
    void multiplyByScalarKnownResult() {
        assertEquals(new Matrix3(14, 6, 16, 24, 0, 4, 8, 10, 10), a().multiply(2.0));
    }

    // ---------- умножение матриц ----------

    @Test
    void multiplyMatrices() {
        assertEquals(new Matrix3(75, 93, 119, 26, 40, 56, 59, 73, 92), a().multiply(b()));
    }

    @Test
    @DisplayName("Умножение матриц не коммутативно")
    void matrixMultiplicationIsNotCommutative() {
        assertNotEquals(a().multiply(b()), b().multiply(a()));
    }

    @Test
    void multiplyByIdentityIsNeutral() {
        assertEquals(a(), a().multiply(Matrix3.IDENTITY));
        assertEquals(a(), Matrix3.IDENTITY.multiply(a()));
    }

    @Test
    void multiplyByZeroGivesZero() {
        assertEquals(Matrix3.ZERO, a().multiply(Matrix3.ZERO));
    }

    @Test
    void matrixMultiplicationIsAssociative() {
        Matrix3 c = new Matrix3(0, 1, 0, -1, 0, 2, 3, 1, 1);
        assertEquals(a().multiply(b()).multiply(c), a().multiply(b().multiply(c)));
    }

    @Test
    void multiplyMatrixRejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> a().multiply((Matrix3) null));
        assertEquals("Matrix cannot be null", e.getMessage());
    }

    // ---------- умножение на вектор ----------

    @Test
    void multiplyVector() {
        assertEquals(new Vector3(37, 18, 29), a().multiply(new Vector3(1, 2, 3)));
    }

    @Test
    void identityKeepsVector() {
        Vector3 v = new Vector3(-1, 2.5, 4);
        assertEquals(v, Matrix3.IDENTITY.multiply(v));
    }

    @Test
    void zeroMatrixGivesZeroVector() {
        assertEquals(new Vector3(0, 0, 0), Matrix3.ZERO.multiply(new Vector3(5, 6, 7)));
    }

    @Test
    @DisplayName("Поворот на 90 градусов вокруг оси Z переводит i в j")
    void rotationMatrixRotatesVector() {
        Matrix3 rotZ90 = new Matrix3(0, -1, 0,
                1, 0, 0,
                0, 0, 1);
        assertTrue(new Vector3(0, 1, 0).isCloseTo(rotZ90.multiply(new Vector3(1, 0, 0))));
    }

    @Test
    @DisplayName("(A*B)*v = A*(B*v)")
    void matrixVectorMultiplicationIsCompatibleWithMatrixProduct() {
        Vector3 v = new Vector3(1, -2, 3);
        assertTrue(a().multiply(b()).multiply(v).isCloseTo(a().multiply(b().multiply(v)), EPS));
    }

    @Test
    void multiplyVectorRejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> a().multiply((Vector3) null));
        assertEquals("Vector cannot be null", e.getMessage());
    }

    // ---------- транспонирование ----------

    @Test
    void transpose() {
        assertEquals(new Matrix3(7, 12, 4, 3, 0, 5, 8, 2, 5), a().transpose());
    }

    @Test
    void doubleTransposeIsOriginal() {
        assertEquals(a(), a().transpose().transpose());
    }

    @Test
    void transposeOfProductIsReversedProductOfTransposes() {
        assertEquals(a().multiply(b()).transpose(),
                b().transpose().multiply(a().transpose()));
    }

    @Test
    void transposeOfIdentityAndZero() {
        assertEquals(Matrix3.IDENTITY, Matrix3.IDENTITY.transpose());
        assertEquals(Matrix3.ZERO, Matrix3.ZERO.transpose());
    }

    // ---------- определитель ----------

    @Test
    void determinantKnownValues() {
        assertEquals(254.0, a().determinant(), EPS);
        assertEquals(-3.0, b().determinant(), EPS);
    }

    @Test
    void determinantOfIdentityIsOne() {
        assertEquals(1.0, Matrix3.IDENTITY.determinant(), 0.0);
    }

    @Test
    void determinantOfZeroIsZero() {
        assertEquals(0.0, Matrix3.ZERO.determinant(), 0.0);
    }

    @Test
    void determinantOfSingularMatrixIsZero() {
        // строки линейно зависимы: r3 = 2*r2 - r1
        assertEquals(0.0, new Matrix3(1, 2, 3, 4, 5, 6, 7, 8, 9).determinant(), EPS);
    }

    @Test
    void determinantOfDiagonalMatrixIsProductOfDiagonal() {
        assertEquals(24.0, new Matrix3(2, 0, 0, 0, 3, 0, 0, 0, 4).determinant(), EPS);
    }

    @Test
    void determinantOfTriangularMatrixIsProductOfDiagonal() {
        assertEquals(-30.0, new Matrix3(2, 7, 9, 0, -3, 4, 0, 0, 5).determinant(), EPS);
    }

    @Test
    void determinantIsInvariantUnderTranspose() {
        assertEquals(a().determinant(), a().transpose().determinant(), EPS);
    }

    @Test
    void determinantOfProductIsProductOfDeterminants() {
        assertEquals(a().determinant() * b().determinant(),
                a().multiply(b()).determinant(), EPS);
    }

    @Test
    void swappingTwoRowsFlipsDeterminantSign() {
        Matrix3 swapped = new Matrix3(12, 0, 2, 7, 3, 8, 4, 5, 5);
        assertEquals(-a().determinant(), swapped.determinant(), EPS);
    }

    @Test
    void scalingMatrixScalesDeterminantByCube() {
        assertEquals(8 * a().determinant(), a().multiply(2.0).determinant(), EPS);
    }

    // ---------- equals / hashCode / toString ----------

    @Test
    void equalsAndHashCodeContract() {
        Matrix3 x = a();
        Matrix3 same = a();

        assertEquals(x, x);
        assertEquals(x, same);
        assertEquals(same, x);
        assertEquals(x.hashCode(), same.hashCode());
        assertNotEquals(x, b());
    }

    @Test
    void equalsDetectsSingleElementDifference() {
        Matrix3 other = new Matrix3(7, 3, 8, 12, 0, 2, 4, 5, 6);
        assertNotEquals(a(), other);
    }

    @Test
    void equalsRejectsNullAndOtherTypes() {
        assertNotEquals(null, a());
        assertNotEquals("matrix", a());
        assertNotEquals(Matrix4.IDENTITY, Matrix3.IDENTITY);
    }

    @Test
    void toStringFormat() {
        assertEquals("[7.0, 3.0, 8.0]\n[12.0, 0.0, 2.0]\n[4.0, 5.0, 5.0]\n", a().toString());
    }
}
