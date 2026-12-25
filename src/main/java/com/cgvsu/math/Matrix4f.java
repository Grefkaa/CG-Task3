package com.cgvsu.math;

public final class Matrix4f implements LinearSystem<Vector4f> {
    private static final int SIZE = 4;
    private final MatrixData data;

    public Matrix4f(float[][] rows) {
        this(new MatrixData(SIZE, rows));
    }

    private Matrix4f(MatrixData data) {
        this.data = data;
    }

    public static Matrix4f zero() {
        return new Matrix4f(new MatrixData(SIZE));
    }

    public static Matrix4f identity() {
        return new Matrix4f(MatrixData.identity(SIZE));
    }

    public float get(int row, int column) {
        return data.get(row, column);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Matrix4f other && data.contentEquals(other.data);
    }

    @Override
    public int hashCode() {
        return data.contentHashCode();
    }

    @Override
    public String toString() {
        return data.toString();
    }

    public Matrix4f add(Matrix4f other) {
        return new Matrix4f(data.add(other.data));
    }

    public Matrix4f subtract(Matrix4f other) {
        return new Matrix4f(data.subtract(other.data));
    }

    @Override
    public Vector4f multiply(Vector4f vector) {
        float[] result = data.multiply(new float[]{vector.x, vector.y, vector.z, vector.w});
        return new Vector4f(result[0], result[1], result[2], result[3]);
    }

    public Matrix4f multiply(Matrix4f other) {
        return new Matrix4f(data.multiply(other.data));
    }

    public double determinant() {
        return data.factorize().determinant();
    }

    public Matrix4f inverse() {
        return new Matrix4f(data.factorize().inverse());
    }

    @Override
    public Vector4f solve(Vector4f rhs) {
        float[] column = {rhs.x, rhs.y, rhs.z, rhs.w};
        float[] x = data.factorize().solve(column);
        return new Vector4f(x[0], x[1], x[2], x[3]);
    }

    public Matrix4f transpose() {
        return new Matrix4f(data.transpose());
    }
}
