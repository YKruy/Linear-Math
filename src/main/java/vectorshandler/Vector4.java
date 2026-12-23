package vectorshandler;

import java.util.Objects;

public final class Vector4 implements VectorMath<Vector4> {
    private final double x;
    private final double y;
    private final double z;
    private final double w;

    public Vector4(double x, double y, double z, double w) {
        this.x = x + 0.0;
        this.y = y + 0.0;
        this.z = z + 0.0;
        this.w = w + 0.0;
    }

    public double x() { return x; }
    public double y() { return y; }
    public double z() { return z; }
    public double w() { return w; }

    @Override
    public Vector4 add(Vector4 v) {
        return new Vector4(x + v.x, y + v.y, z + v.z, w + v.w);
    }

    @Override
    public Vector4 subtract(Vector4 v) {
        return new Vector4(x - v.x, y - v.y, z - v.z, w - v.w);
    }

    @Override
    public Vector4 multiply(double lambda) {
        return new Vector4(x * lambda, y * lambda, z * lambda, w * lambda);
    }

    @Override
    public double length() {
        return Math.sqrt(x * x + y * y + z * z + w * w);
    }

    @Override
    public double dotProduct(Vector4 v) {
        return x * v.x + y * v.y + z * v.z + w * v.w;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ", " + w + ')';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector4)) return false;
        Vector4 other = (Vector4) o;
        return Double.compare(x, other.x) == 0
                && Double.compare(y, other.y) == 0
                && Double.compare(z, other.z) == 0
                && Double.compare(w, other.w) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z, w);
    }

    @Override
    public boolean isCloseTo(Vector4 v, double eps) {
        return Math.abs(x - v.x) <= eps && Math.abs(y - v.y) <= eps
                && Math.abs(z - v.z) <= eps && Math.abs(w - v.w) <= eps;
    }
}