package com.cgvsu.math;

public final class Matrix3f implements LinearSystem<Vector3f> {
    private static final int SIZE = 3;
    private final MatrixData data;

    public Matrix3f(float[][] rows) {
        this(new MatrixData(SIZE, rows));
    }

    private Matrix3f(MatrixData data) {
        this.data = data;
    }

    public static Matrix3f zero() {
        return new Matrix3f(new MatrixData(SIZE));
    }

    public static Matrix3f identity() {
        return new Matrix3f(MatrixData.identity(SIZE));
    }

    public float get(int row, int column) {
        return data.get(row, column);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Matrix3f other && data.contentEquals(other.data);
    }

    @Override
    public int hashCode() {
        return data.contentHashCode();
    }

    @Override
    public String toString() {
        return data.toString();
    }

    public Matrix3f add(Matrix3f other) {
        return new Matrix3f(data.add(other.data));
    }

    public Matrix3f subtract(Matrix3f other) {
        return new Matrix3f(data.subtract(other.data));
    }

    @Override
    public Vector3f multiply(Vector3f vector) {
        float[] result = data.multiply(new float[]{vector.x, vector.y, vector.z});
        return new Vector3f(result[0], result[1], result[2]);
    }

    public Matrix3f multiply(Matrix3f other) {
        return new Matrix3f(data.multiply(other.data));
    }

    public double determinant() {
        return data.factorize().determinant();
    }

    public Matrix3f inverse() {
        return new Matrix3f(data.factorize().inverse());
    }

    @Override
    public Vector3f solve(Vector3f rhs) {
        float[] column = {rhs.x, rhs.y, rhs.z};
        float[] x = data.factorize().solve(column);
        return new Vector3f(x[0], x[1], x[2]);
    }

    public Matrix3f transpose() {
        return new Matrix3f(data.transpose());
    }
}
