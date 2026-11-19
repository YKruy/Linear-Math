import matrixhandler.Matrix3;
import vectorshandler.Vector3;

public class Main {
    public static void main(String[] args) {
        Matrix3 m = new Matrix3(7,3,8,12,0,2,4,5,5);

        System.out.println(m);
        System.out.println(m.determinant());
    }
}