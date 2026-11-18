import vectorshandler.Vector3D;

public class Main {
    public static void main(String[] args) {
        Vector3D v1 = new Vector3D(3, 6, 7);
        Vector3D v2 = new Vector3D(2, 4, 9);

        System.out.println(v1.dotProduct(v2));
        System.out.println(v1.vectorProduct(v2).toString());
    }
}