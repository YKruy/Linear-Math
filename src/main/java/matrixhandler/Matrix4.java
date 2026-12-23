package matrixhandler;

import vectorshandler.Vector4;

import java.util.Arrays;
import java.util.Objects;

public final class Matrix4 implements MatrixMath<Matrix4, Vector4> {
    public static final Matrix4 ZERO = new Matrix4(new double[4][4], true);

    public static final Matrix4 IDENTITY = new Matrix4(new double[][] {
            {1, 0, 0, 0},
            {0, 1, 0, 0},
            {0, 0, 1, 0},
            {0, 0, 0, 1}
    }, true);

    private final double[][] m;

    public Matrix4(double[][] source) {
        this(validatedCopy(source), true);
    }

    public Matrix4( double a11, double a12, double a13, double a14,
                    double a21, double a22, double a23, double a24,
                    double a31, double a32, double a33, double a34,
                    double a41, double a42, double a43, double a44 ) {
        this(new double[][] {
                {a11, a12, a13, a14},
                {a21, a22, a23, a24},
                {a31, a32, a33, a34},
                {a41, a42, a43, a44}
        }, true);
    }

    private Matrix4(double[][] data, boolean trusted) {
        this.m = data;
    }

    private static Matrix4 of(double[][] data) {
        return new Matrix4(data, true);
    }

    private static double[][] validatedCopy(double[][] source) {
        Objects.requireNonNull(source, "Matrix data cannot be null");

        if (source.length != 4) {
            throw new IllegalArgumentException("Matrix must be 4x4");
        }

        double[][] copy = new double[4][];

        for (int i = 0; i < 4; i++) {
            Objects.requireNonNull(source[i], "Matrix row cannot be null");

            if (source[i].length != 4) {
                throw new IllegalArgumentException("Matrix must be 4x4");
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
    public Matrix4 add(Matrix4 other) {
        Objects.requireNonNull(other, "Matrix cannot be null");

        double[][] data = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                data[i][j] = get(i, j) + other.get(i, j);
            }
        }

        return of(data);
    }

    @Override
    public Matrix4 subtract(Matrix4 other) {
        Objects.requireNonNull(other, "Matrix cannot be null");

        double[][] data = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                data[i][j] = get(i, j) - other.get(i, j);
            }
        }

        return of(data);
    }

    @Override
    public Matrix4 multiply(double lambda) {

        double[][] data = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                data[i][j] = get(i, j) * lambda;
            }
        }

        return of(data);

    }

    @Override
    public Matrix4 multiply(Matrix4 other) {
        Objects.requireNonNull(other, "Matrix cannot be null");

        double[][] data = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                data[i][j] = get(i, 0) * other.get(0, j) +
                        get(i, 1) * other.get(1, j) +
                        get(i, 2) * other.get(2, j) +
                        get(i, 3) * other.get(3, j);
            }
        }

        return of(data);
    }

    @Override
    public Vector4 multiply(Vector4 v) {
        Objects.requireNonNull(v, "Vector cannot be null");

        double[] result = new double[4];
        double[] vector = {v.x(), v.y(), v.z(), v.w()};

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i] += get(i, j) * vector[j];
            }
        }

        return new Vector4(result[0], result[1], result[2], result[3]);
    }

    @Override
    public Matrix4 transpose() {
        double[][] data = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                data[i][j] = get(j, i);
            }
        }

        return of(data);
    }

    public Matrix3 minor(int row, int col) {
        double[][] data = new double[3][3];

        for (int i = 0, ri = 0; i < 4; i++) {
            if (i == row) continue;
            for (int j = 0, rj = 0; j < 4; j++) {
                if (j == col) continue;
                data[ri][rj] = get(i, j);
                rj++;
            }
            ri++;
        }

        return new Matrix3(data);
    }

    @Override
    public double determinant() {
        double det = 0;

        for (int j = 0; j < 4; j++) {
            double sign = (j % 2 == 0) ? 1 : -1;

            det += sign * get(0, j) * minor(0, j).determinant();
        }

        return det;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Matrix4 other && Arrays.deepEquals(m, other.m);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(m);
    }

    @Override
    public String toString() {
        return Arrays.toString(this.get(0)) + '\n' +
                Arrays.toString(this.get(1)) + '\n' +
                Arrays.toString(this.get(2)) + '\n' +
                Arrays.toString(this.get(3)) + '\n';
    }
}
