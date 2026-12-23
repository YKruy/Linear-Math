package matrixhandler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import vectorshandler.Vector4;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class Matrix4Test {
    private static final double EPS = 1e-9;

    /** Классический пример, определитель равен 30. */
    private static Matrix4 c() {
        return new Matrix4(1, 0, 2, -1,
                3, 0, 0, 5,
                2, 1, 4, -3,
                1, 0, 5, 0);
    }

    private static Matrix4 diag() {
        return new Matrix4(2, 0, 0, 0,
                0, 3, 0, 0,
                0, 0, 4, 0,
                0, 0, 0, 5);
    }

    /** Числа от 1 до 16 по строкам, определитель равен 0. */
    private static Matrix4 sequence() {
        return new Matrix4(1, 2, 3, 4,
                5, 6, 7, 8,
                9, 10, 11, 12,
                13, 14, 15, 16);
    }

    // ---------- конструкторы ----------

    @Test
    @DisplayName("Конструктор из 16 чисел заполняет матрицу 4x4 по строкам")
    void sixteenArgumentConstructorFillsRowByRow() {
        Matrix4 m = sequence();
        double expected = 1;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expected++, m.get(i, j), 0.0);
            }
        }
    }

    @Test
    void arrayConstructorProducesSameMatrixAsSixteenArgumentOne() {
        double[][] data = {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}};
        assertEquals(sequence(), new Matrix4(data));
    }

    @Test
    void arrayConstructorMakesDefensiveCopy() {
        double[][] source = {{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}};
        Matrix4 m = new Matrix4(source);

        source[0][0] = 100;
        source[3] = new double[]{9, 9, 9, 9};

        assertEquals(Matrix4.IDENTITY, m);
    }

    @Test
    void arrayConstructorRejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Matrix4((double[][]) null));
        assertEquals("Matrix data cannot be null", e.getMessage());
    }

    @Test
    void arrayConstructorRejectsNullRow() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Matrix4(new double[][]{{1, 2, 3, 4}, null, {1, 2, 3, 4}, {1, 2, 3, 4}}));
        assertEquals("Matrix row cannot be null", e.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidShapes")
    void arrayConstructorRejectsWrongShape(String description, double[][] data) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Matrix4(data));
        assertEquals("Matrix must be 4x4", e.getMessage());
    }

    static Stream<Arguments> invalidShapes() {
        return Stream.of(
                Arguments.of("пустой массив", new double[0][0]),
                Arguments.of("матрица 3x3", new double[3][3]),
                Arguments.of("5 строк", new double[5][4]),
                Arguments.of("строка длиной 3",
                        new double[][]{{1, 2, 3, 4}, {1, 2, 3}, {1, 2, 3, 4}, {1, 2, 3, 4}}),
                Arguments.of("строка длиной 5",
                        new double[][]{{1, 2, 3, 4}, {1, 2, 3, 4, 5}, {1, 2, 3, 4}, {1, 2, 3, 4}})
        );
    }

    // ---------- константы ----------

    @Test
    void zeroConstantContainsOnlyZeros() {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(0.0, Matrix4.ZERO.get(i, j), 0.0);
            }
        }
    }

    @Test
    void identityConstantHasOnesOnDiagonal() {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(i == j ? 1.0 : 0.0, Matrix4.IDENTITY.get(i, j), 0.0);
            }
        }
    }

    @Test
    void constantsCannotBeCorruptedThroughRowAccessor() {
        Matrix4.IDENTITY.get(0)[0] = 42;
        Matrix4.ZERO.get(1)[1] = 42;

        assertEquals(1.0, Matrix4.IDENTITY.get(0, 0), 0.0);
        assertEquals(0.0, Matrix4.ZERO.get(1, 1), 0.0);
    }

    // ---------- доступ к элементам ----------

    @Test
    void getRowReturnsRow() {
        assertArrayEquals(new double[]{5, 6, 7, 8}, sequence().get(1), 0.0);
    }

    @Test
    void getRowReturnsCopy() {
        Matrix4 m = sequence();
        m.get(0)[0] = -1;
        assertEquals(1.0, m.get(0, 0), 0.0);
    }

    @Test
    void getElement() {
        assertEquals(4.0, sequence().get(0, 3), 0.0);
        assertEquals(13.0, sequence().get(3, 0), 0.0);
    }

    @ParameterizedTest(name = "get({0}, {1}) вне границ")
    @MethodSource("outOfRangeIndices")
    void getElementOutOfBoundsThrows(int i, int j) {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sequence().get(i, j));
    }

    static Stream<Arguments> outOfRangeIndices() {
        return Stream.of(
                Arguments.of(-1, 0), Arguments.of(4, 0),
                Arguments.of(0, -1), Arguments.of(0, 4)
        );
    }

    @Test
    void getRowOutOfBoundsThrows() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sequence().get(4));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sequence().get(-1));
    }

    // ---------- сложение, вычитание ----------

    @Test
    void add() {
        Matrix4 expected = new Matrix4(2, 2, 5, 3,
                8, 6, 7, 13,
                11, 11, 15, 9,
                14, 14, 20, 16);
        assertEquals(expected, sequence().add(c()));
    }

    @Test
    void addIsCommutative() {
        assertEquals(sequence().add(c()), c().add(sequence()));
    }

    @Test
    void addZeroIsNeutral() {
        assertEquals(c(), c().add(Matrix4.ZERO));
    }

    @Test
    void subtract() {
        Matrix4 expected = new Matrix4(0, 2, 1, 5,
                2, 6, 7, 3,
                7, 9, 7, 15,
                12, 14, 10, 16);
        assertEquals(expected, sequence().subtract(c()));
    }

    @Test
    void subtractSelfGivesZero() {
        assertEquals(Matrix4.ZERO, c().subtract(c()));
    }

    @Test
    void addAndSubtractRejectNull() {
        assertEquals("Matrix cannot be null",
                assertThrows(NullPointerException.class, () -> c().add(null)).getMessage());
        assertEquals("Matrix cannot be null",
                assertThrows(NullPointerException.class, () -> c().subtract(null)).getMessage());
    }

    // ---------- умножение на число ----------

    @ParameterizedTest(name = "C * {0}")
    @MethodSource("scalars")
    void multiplyByScalar(double k) {
        Matrix4 result = c().multiply(k);
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(c().get(i, j) * k, result.get(i, j), EPS);
            }
        }
    }

    static Stream<Arguments> scalars() {
        return Stream.of(Arguments.of(0.0), Arguments.of(1.0), Arguments.of(-1.0),
                Arguments.of(2.0), Arguments.of(0.5));
    }

    @Test
    void multiplyByScalarKnownResult() {
        assertEquals(new Matrix4(2, 0, 4, -2,
                6, 0, 0, 10,
                4, 2, 8, -6,
                2, 0, 10, 0), c().multiply(2.0));
    }

    // ---------- умножение матриц ----------

    @Test
    void multiplyMatrices() {
        // C * diag(2,3,4,5): столбцы C умножаются на 2, 3, 4, 5
        Matrix4 expected = new Matrix4(2, 0, 8, -5,
                6, 0, 0, 25,
                4, 3, 16, -15,
                2, 0, 20, 0);
        assertEquals(expected, c().multiply(diag()));
    }

    @Test
    void multiplyMatricesGeneralCase() {
        Matrix4 s = sequence();
        Matrix4 expected = new Matrix4(
                1 * 1 + 2 * 3 + 3 * 2 + 4 * 1, 0 + 0 + 3 * 1 + 0, 1 * 2 + 3 * 4 + 4 * 5, 1 * -1 + 2 * 5 + 3 * -3,
                5 * 1 + 6 * 3 + 7 * 2 + 8 * 1, 0 + 0 + 7 * 1 + 0, 5 * 2 + 7 * 4 + 8 * 5, 5 * -1 + 6 * 5 + 7 * -3,
                9 * 1 + 10 * 3 + 11 * 2 + 12 * 1, 0 + 0 + 11 * 1 + 0, 9 * 2 + 11 * 4 + 12 * 5, 9 * -1 + 10 * 5 + 11 * -3,
                13 * 1 + 14 * 3 + 15 * 2 + 16 * 1, 0 + 0 + 15 * 1 + 0, 13 * 2 + 15 * 4 + 16 * 5, 13 * -1 + 14 * 5 + 15 * -3);
        assertEquals(expected, s.multiply(c()));
    }

    @Test
    void matrixMultiplicationIsNotCommutative() {
        assertNotEquals(sequence().multiply(c()), c().multiply(sequence()));
    }

    @Test
    void multiplyByIdentityIsNeutral() {
        assertEquals(c(), c().multiply(Matrix4.IDENTITY));
        assertEquals(c(), Matrix4.IDENTITY.multiply(c()));
    }

    @Test
    void multiplyByZeroGivesZero() {
        assertEquals(Matrix4.ZERO, c().multiply(Matrix4.ZERO));
    }

    @Test
    void matrixMultiplicationIsAssociative() {
        assertEquals(c().multiply(diag()).multiply(sequence()),
                c().multiply(diag().multiply(sequence())));
    }

    @Test
    void multiplyMatrixRejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> c().multiply((Matrix4) null));
        assertEquals("Matrix cannot be null", e.getMessage());
    }

    // ---------- умножение на вектор ----------

    @Test
    void multiplyVector() {
        assertEquals(new Vector4(3, 23, 4, 16), c().multiply(new Vector4(1, 2, 3, 4)));
    }

    @Test
    void identityKeepsVector() {
        Vector4 v = new Vector4(-1, 2.5, 4, 1);
        assertEquals(v, Matrix4.IDENTITY.multiply(v));
    }

    @Test
    void zeroMatrixGivesZeroVector() {
        assertEquals(new Vector4(0, 0, 0, 0), Matrix4.ZERO.multiply(new Vector4(1, 2, 3, 4)));
    }

    @Test
    @DisplayName("Матрица переноса сдвигает точку (w = 1) и не двигает направление (w = 0)")
    void translationMatrixMovesPointsButNotDirections() {
        Matrix4 translation = new Matrix4(1, 0, 0, 10,
                0, 1, 0, 20,
                0, 0, 1, 30,
                0, 0, 0, 1);
        assertEquals(new Vector4(11, 22, 33, 1), translation.multiply(new Vector4(1, 2, 3, 1)));
        assertEquals(new Vector4(1, 2, 3, 0), translation.multiply(new Vector4(1, 2, 3, 0)));
    }

    @Test
    void matrixVectorMultiplicationIsCompatibleWithMatrixProduct() {
        Vector4 v = new Vector4(1, -2, 3, -4);
        assertTrue(c().multiply(diag()).multiply(v)
                .isCloseTo(c().multiply(diag().multiply(v)), EPS));
    }

    @Test
    void multiplyVectorRejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> c().multiply((Vector4) null));
        assertEquals("Vector cannot be null", e.getMessage());
    }

    // ---------- транспонирование ----------

    @Test
    void transpose() {
        assertEquals(new Matrix4(1, 5, 9, 13,
                2, 6, 10, 14,
                3, 7, 11, 15,
                4, 8, 12, 16), sequence().transpose());
    }

    @Test
    void doubleTransposeIsOriginal() {
        assertEquals(c(), c().transpose().transpose());
    }

    @Test
    void transposeOfProductIsReversedProductOfTransposes() {
        assertEquals(c().multiply(sequence()).transpose(),
                sequence().transpose().multiply(c().transpose()));
    }

    @Test
    void transposeOfIdentityAndZero() {
        assertEquals(Matrix4.IDENTITY, Matrix4.IDENTITY.transpose());
        assertEquals(Matrix4.ZERO, Matrix4.ZERO.transpose());
    }

    // ---------- минор ----------

    @Test
    void minorRemovesRowAndColumn() {
        assertEquals(new Matrix3(6, 7, 8, 10, 11, 12, 14, 15, 16), sequence().minor(0, 0));
        assertEquals(new Matrix3(1, 2, 4, 9, 10, 12, 13, 14, 16), sequence().minor(1, 2));
        assertEquals(new Matrix3(2, 3, 4, 6, 7, 8, 14, 15, 16), sequence().minor(2, 0));
        assertEquals(new Matrix3(1, 2, 3, 5, 6, 7, 9, 10, 11), sequence().minor(3, 3));
    }

    @ParameterizedTest(name = "minor({0}, {1}) имеет размер 3x3 и не содержит вычеркнутых элементов")
    @MethodSource("allCells")
    void minorExcludesRowAndColumn(int row, int col) {
        Matrix4 m = sequence();
        Matrix3 minor = m.minor(row, col);

        int ri = 0;
        for (int i = 0; i < 4; i++) {
            if (i == row) continue;
            int rj = 0;
            for (int j = 0; j < 4; j++) {
                if (j == col) continue;
                assertEquals(m.get(i, j), minor.get(ri, rj), 0.0);
                rj++;
            }
            ri++;
        }
    }

    static Stream<Arguments> allCells() {
        Stream.Builder<Arguments> b = Stream.builder();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                b.add(Arguments.of(i, j));
            }
        }
        return b.build();
    }

    @Test
    void minorOfIdentityOnDiagonalIsIdentity3() {
        for (int k = 0; k < 4; k++) {
            assertEquals(Matrix3.IDENTITY, Matrix4.IDENTITY.minor(k, k));
        }
    }

    @Test
    void minorDoesNotModifyOriginal() {
        Matrix4 m = sequence();
        m.minor(1, 1);
        assertEquals(sequence(), m);
    }

    // ---------- определитель ----------

    @Test
    void determinantKnownValue() {
        assertEquals(30.0, c().determinant(), EPS);
    }

    @Test
    void determinantOfIdentityIsOne() {
        assertEquals(1.0, Matrix4.IDENTITY.determinant(), 0.0);
    }

    @Test
    void determinantOfZeroIsZero() {
        assertEquals(0.0, Matrix4.ZERO.determinant(), 0.0);
    }

    @Test
    void determinantOfSingularMatrixIsZero() {
        assertEquals(0.0, sequence().determinant(), EPS);
    }

    @Test
    void determinantOfDiagonalMatrixIsProductOfDiagonal() {
        assertEquals(120.0, diag().determinant(), EPS);
    }

    @Test
    void determinantOfTriangularMatrixIsProductOfDiagonal() {
        Matrix4 upper = new Matrix4(2, 7, 9, 1,
                0, -3, 4, 8,
                0, 0, 5, 6,
                0, 0, 0, 2);
        assertEquals(-60.0, upper.determinant(), EPS);
    }

    @Test
    void determinantIsInvariantUnderTranspose() {
        assertEquals(c().determinant(), c().transpose().determinant(), EPS);
    }

    @Test
    void determinantOfProductIsProductOfDeterminants() {
        assertEquals(c().determinant() * diag().determinant(),
                c().multiply(diag()).determinant(), EPS);
    }

    @Test
    void swappingTwoRowsFlipsDeterminantSign() {
        Matrix4 swapped = new Matrix4(3, 0, 0, 5,
                1, 0, 2, -1,
                2, 1, 4, -3,
                1, 0, 5, 0);
        assertEquals(-c().determinant(), swapped.determinant(), EPS);
    }

    @Test
    void scalingMatrixScalesDeterminantByFourthPower() {
        assertEquals(16 * c().determinant(), c().multiply(2.0).determinant(), EPS);
    }

    @Test
    @DisplayName("Определитель совпадает с разложением по любой строке через миноры")
    void determinantEqualsCofactorExpansionAlongAnyRow() {
        for (int row = 0; row < 4; row++) {
            double det = 0;
            for (int col = 0; col < 4; col++) {
                double sign = ((row + col) % 2 == 0) ? 1 : -1;
                det += sign * c().get(row, col) * c().minor(row, col).determinant();
            }
            assertEquals(c().determinant(), det, EPS, "row " + row);
        }
    }

    // ---------- equals / hashCode / toString ----------

    @Test
    void equalsAndHashCodeContract() {
        Matrix4 x = c();
        Matrix4 same = c();

        assertEquals(x, x);
        assertEquals(x, same);
        assertEquals(same, x);
        assertEquals(x.hashCode(), same.hashCode());
        assertNotEquals(x, sequence());
    }

    @Test
    void equalsDetectsSingleElementDifference() {
        Matrix4 other = new Matrix4(1, 0, 2, -1,
                3, 0, 0, 5,
                2, 1, 4, -3,
                1, 0, 5, 1);
        assertNotEquals(c(), other);
    }

    @Test
    void equalsRejectsNullAndOtherTypes() {
        assertNotEquals(null, c());
        assertNotEquals("matrix", c());
        assertNotEquals(Matrix3.IDENTITY, Matrix4.IDENTITY);
    }

    @Test
    void toStringFormat() {
        assertEquals("[1.0, 0.0, 2.0, -1.0]\n[3.0, 0.0, 0.0, 5.0]\n"
                        + "[2.0, 1.0, 4.0, -3.0]\n[1.0, 0.0, 5.0, 0.0]\n",
                c().toString());
    }
}
