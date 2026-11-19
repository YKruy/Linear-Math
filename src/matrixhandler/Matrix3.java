package matrixhandler;

import vectorshandler.Vector3;

import java.util.Arrays;
import java.util.Objects;

public final class Matrix3 implements MatrixMath<Matrix3, Vector3> {
    private final double[][] m;

    public Matrix3(double[][] m) {
        if (m.length != 3 ||
            m[0].length != 3 ||
            m[1].length != 3 ||
            m[2].length != 3) {
            throw new IllegalArgumentException("Matrix must be 3x3");
        }

        this.m = new double[3][3];

        for (int i = 0; i < 3; i++) {
            this.m[i] = m[i].clone();
        }
    }

    public Matrix3(
            double a11, double a12, double a13,
            double a21, double a22, double a23,
            double a31, double a32, double a33
    ) {
        this.m = new double[][] {
                {a11, a12, a13},
                {a21, a22, a23},
                {a31, a32, a33}
        };
    }

    public double[] get(int i) {
        return this.m[i];
    }

    public double get(int i, int j) {
        return this.m[i][j];
    }

    @Override
    public Matrix3 add(Matrix3 m) {
        Objects.requireNonNull(m, "Matrix cannot be null");

        double[][] mData = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                mData[i][j] = get(i, j) + m.get(i, j);
            }
        }

        return new Matrix3(mData);
    }

    @Override
    public Matrix3 subtract(Matrix3 m) {
        Objects.requireNonNull(m, "Matrix cannot be null");

        double[][] mData = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                mData[i][j] = get(i, j) - m.get(i, j);
            }
        }

        return new Matrix3(mData);
    }

    @Override
    public Matrix3 multiply(double lambda) {
        double[][] mData = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                mData[i][j] = get(i, j) * lambda;
            }
        }

        return new Matrix3(mData);

    }

    @Override
    public Matrix3 multiply(Matrix3 m) {
        Objects.requireNonNull(m, "Matrix cannot be null");

        double[][] mData = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                mData[i][j] = get(i, 0) * m.get(0, j) +
                                get(i, 1) * m.get(1, j) +
                                get(i, 2) * m.get(2, j);
            }
        }

        return new Matrix3(mData);

    }

    @Override
    public Vector3 multiply(Vector3 v) {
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
        double[][] m = new double[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                m[i][j] = get(j,i);
            }
        }

        return new Matrix3(m);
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
    public String toString() {
        StringBuilder s = new StringBuilder();
        s.append(Arrays.toString(this.get(0))).append('\n');
        s.append(Arrays.toString(this.get(1))).append('\n');
        s.append(Arrays.toString(this.get(2))).append('\n');

        return s.toString();
    }
}
