package matrixhandler;

import vectorshandler.Vector3;

import java.util.Arrays;
import java.util.Objects;

public final class Matrix3 implements MatrixMath<Matrix3, Vector3> {
    public static final Matrix3 ZERO = new Matrix3(new double[3][3], true);

    public static final Matrix3 IDENTITY = new Matrix3(new double[][] {
            {1, 0, 0},
            {0, 1, 0},
            {0, 0, 1}
    }, true);

    private final double[][] m;

    public Matrix3(double[][] source) {
        this(validatedCopy(source), true);
    }

    public Matrix3( double a11, double a12, double a13,
                    double a21, double a22, double a23,
                    double a31, double a32, double a33 ) {
        this(new double[][] {
                {a11, a12, a13},
                {a21, a22, a23},
                {a31, a32, a33}
        }, true);
    }

    private Matrix3(double[][] data, boolean trusted) {
        this.m = data;
    }

    private static Matrix3 of(double[][] data) {
        return new Matrix3(data, true);
    }

    private static double[][] validatedCopy(double[][] source) {
        Objects.requireNonNull(source, "Matrix data cannot be null");

        if (source.length != 3) {
            throw new IllegalArgumentException("Matrix must be 3x3");
        }

        double[][] copy = new double[3][];

        for (int i = 0; i < 3; i++) {
            Objects.requireNonNull(source[i], "Matrix row cannot be null");

            if (source[i].length != 3) {
                throw new IllegalArgumentException("Matrix must be 3x3");
            }

            copy[i] = source[i].clone();
        }

        return copy;
    }

    public double[] get(int i) {
        return this.m[i].clone();
    }

    public double get(int i, int j) {
        return this.m[i][j];
    }

    @Override
    public Matrix3 add(Matrix3 other) {
        Objects.requireNonNull(other, "Matrix cannot be null");

        double[][] data = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                data[i][j] = get(i, j) + other.get(i, j);
            }
        }

        return of(data);
    }

    @Override
    public Matrix3 subtract(Matrix3 other) {
        Objects.requireNonNull(other, "Matrix cannot be null");

        double[][] data = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                data[i][j] = get(i, j) - other.get(i, j);
            }
        }

        return of(data);
    }

    @Override
    public Matrix3 multiply(double lambda) {
        double[][] data = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                data[i][j] = get(i, j) * lambda;
            }
        }

        return of(data);
    }

    @Override
    public Matrix3 multiply(Matrix3 other) {
        Objects.requireNonNull(other, "Matrix cannot be null");

        double[][] data = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                data[i][j] = get(i, 0) * other.get(0, j) +
                        get(i, 1) * other.get(1, j) +
                        get(i, 2) * other.get(2, j);
            }
        }

        return of(data);
    }

    @Override
    public Vector3 multiply(Vector3 v) {
        Objects.requireNonNull(v, "Vector cannot be null");

        double[] result = new double[3];
        double[] vector = {v.x(), v.y(), v.z()};

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                result[i] += get(i, j) * vector[j];
            }
        }

        return new Vector3(result[0], result[1], result[2]);
    }

    @Override
    public Matrix3 transpose() {
        double[][] data = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                data[i][j] = get(j, i);
            }
        }

        return of(data);
    }

    @Override
    public double determinant() {
        return get(0, 0) * get(1, 1) * get(2, 2) +
                get(0, 1) * get(1, 2) * get(2, 0) +
                get(0, 2) * get(1, 0) * get(2, 1) -
                get(0, 2) * get(1, 1) * get(2, 0) -
                get(0, 0) * get(1, 2) * get(2, 1) -
                get(0, 1) * get(1, 0) * get(2, 2);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Matrix3 other && Arrays.deepEquals(m, other.m);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(m);
    }

    @Override
    public String toString() {
        return Arrays.toString(this.get(0)) + '\n' +
                Arrays.toString(this.get(1)) + '\n' +
                Arrays.toString(this.get(2)) + '\n';
    }
}
