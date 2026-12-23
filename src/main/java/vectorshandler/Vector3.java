package vectorshandler;

import java.util.Objects;

public final class Vector3 implements VectorMath<Vector3>{
    private final double x;
    private final double y;
    private final double z;

    public Vector3(double x, double y, double z) {
        this.x = x + 0.0;
        this.y = y + 0.0;
        this.z = z + 0.0;
    }

    public double x() { return x; }
    public double y() { return y; }
    public double z() { return z; }

    @Override
    public Vector3 add(Vector3 v) {
        return new Vector3(x + v.x, y + v.y, z + v.z);
    }

    @Override
    public Vector3 subtract(Vector3 v) {
        return new Vector3(x - v.x, y - v.y, z - v.z);
    }

    @Override
    public Vector3 multiply(double lambda) {
        return new Vector3(x * lambda, y * lambda, z * lambda);
    }

    @Override
    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    @Override
    public double dotProduct(Vector3 v) {
        return x * v.x + y * v.y + z * v.z;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ')';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector3)) return false;
        Vector3 other = (Vector3) o;
        return Double.compare(x, other.x) == 0
                && Double.compare(y, other.y) == 0
                && Double.compare(z, other.z) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public boolean isCloseTo(Vector3 v, double eps) {
        return Math.abs(x - v.x) <= eps && Math.abs(y - v.y) <= eps && Math.abs(z - v.z) <= eps;
    }

    public Vector3 vectorProduct(Vector3 v) {
        double i = y * v.z - z * v.y;
        double j = z * v.x - x * v.z;
        double k = x * v.y - y * v.x;

        return new Vector3(i, j, k);
    }
}