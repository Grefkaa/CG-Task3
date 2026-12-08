package com.cgvsu.math;

/** Неизменяемая матрица 4×4, действующая на векторы-столбцы слева. */
public final class Matrix4f {
    private static final int SIZE = 4;
    private final MatrixData data;

    /** Копирует 4 строки по 4 элемента. */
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

    /** Индексы строки и столбца начинаются с нуля. */
    public float get(int row, int column) {
        return data.get(row, column);
    }

    public Matrix4f add(Matrix4f other) {
        return new Matrix4f(data.add(other.data));
    }

    public Matrix4f subtract(Matrix4f other) {
        return new Matrix4f(data.subtract(other.data));
    }

    /** Возвращает произведение этой матрицы на вектор-столбец. */
    public Vector4f multiply(Vector4f vector) {
        float[] result = data.multiply(new float[]{vector.x, vector.y, vector.z, vector.w});
        return new Vector4f(result[0], result[1], result[2], result[3]);
    }

    /** Возвращает произведение this × other. */
    public Matrix4f multiply(Matrix4f other) {
        return new Matrix4f(data.multiply(other.data));
    }

    public Matrix4f transpose() {
        return new Matrix4f(data.transpose());
    }
}
