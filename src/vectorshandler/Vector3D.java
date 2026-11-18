package vectorshandler;

import java.util.Objects;

public final class Vector3D implements VectorMath<Vector3D>{
    private final double x;
    private final double y;
    private final double z;

    public Vector3D(double x, double y, double z) {
        this.x = x + 0.0;
        this.y = y + 0.0;
        this.z = z + 0.0;
    }

    public double x() { return x; }
    public double y() { return y; }
    public double z() { return z; }

    @Override
    public Vector3D add(Vector3D v) {
        return new Vector3D(x + v.x, y + v.y, z + v.z);
    }

    @Override
    public Vector3D subtract(Vector3D v) {
        return new Vector3D(x - v.x, y - v.y, z - v.z);
    }

    @Override
    public Vector3D multiply(double lambda) {
        return new Vector3D(x * lambda, y * lambda, z * lambda);
    }

    @Override
    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    @Override
    public double dotProduct(Vector3D v) {
        return x * v.x + y * v.y + z * v.z;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ')';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector3D)) return false;
        Vector3D other = (Vector3D) o;
        return Double.compare(x, other.x) == 0
                && Double.compare(y, other.y) == 0
                && Double.compare(z, other.z) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public boolean isCloseTo(Vector3D v, double eps) {
        return Math.abs(x - v.x) <= eps && Math.abs(y - v.y) <= eps && Math.abs(z - v.z) <= eps;
    }

    public Vector3D vectorProduct(Vector3D v) {
        double i = y * v.z - z * v.y;
        double j = z * v.x - x * v.z;
        double k = x * v.y - y * v.x;

        return new Vector3D(i, j, k);
    }
}