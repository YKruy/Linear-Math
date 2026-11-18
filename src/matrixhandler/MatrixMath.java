package matrixhandler;

import vectorshandler.Vector3D;
import vectorshandler.Vector4D;
import vectorshandler.VectorMath;

public interface MatrixMath<M extends MatrixMath<M, V>, V extends VectorMath<V>> {
    M add(M m);

    M subtract(M m);

    M multiply(double lambda);

    M multiply(M m);

    V multiply(V v);

    M transpose();

    double determinant();
}
