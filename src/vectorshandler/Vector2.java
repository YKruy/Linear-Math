package vectorshandler;

import java.util.Objects;

public final class Vector2 implements VectorMath<Vector2> {
    private final double x;
    private final double y;

    public Vector2(double x, double y) {
        this.x = x + 0.0;
        this.y = y + 0.0;
    }

    public double x() { return x; }
    public double y() { return y; }

    @Override
    public Vector2 add(Vector2 v) {
        return new Vector2(x + v.x, y + v.y);
    }

    @Override
    public Vector2 subtract(Vector2 v) {
        return new Vector2(x - v.x, y - v.y);
    }

    @Override
    public Vector2 multiply(double lambda) {
        return new Vector2(x * lambda, y * lambda);
    }

    @Override
    public double length() {
        return Math.sqrt(x*x + y*y);
    }

    @Override
    public double dotProduct(Vector2 v) {
        return x * v.x + y * v.y;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ')';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector2)) return false;
        Vector2 other = (Vector2) o;
        return Double.compare(x, other.x) == 0
                && Double.compare(y, other.y) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public boolean isCloseTo(Vector2 v, double eps) {
        return Math.abs(x - v.x) <= eps && Math.abs(y - v.y) <= eps;
    }
}