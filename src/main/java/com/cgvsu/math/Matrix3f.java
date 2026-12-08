package com.cgvsu.math;

/** Неизменяемая матрица 3×3, действующая на векторы-столбцы слева. */
public final class Matrix3f {
    private static final int SIZE = 3;
    private final MatrixData data;

    /** Копирует 3 строки по 3 элемента. */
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

    /** Индексы строки и столбца начинаются с нуля. */
    public float get(int row, int column) {
        return data.get(row, column);
    }

    public Matrix3f add(Matrix3f other) {
        return new Matrix3f(data.add(other.data));
    }

    public Matrix3f subtract(Matrix3f other) {
        return new Matrix3f(data.subtract(other.data));
    }

    /** Возвращает произведение этой матрицы на вектор-столбец. */
    public Vector3f multiply(Vector3f vector) {
        float[] result = data.multiply(new float[]{vector.x, vector.y, vector.z});
        return new Vector3f(result[0], result[1], result[2]);
    }

    /** Возвращает произведение this × other. */
    public Matrix3f multiply(Matrix3f other) {
        return new Matrix3f(data.multiply(other.data));
    }

    /** Для численно вырожденной матрицы возвращает ноль. */
    public double determinant() {
        return data.factorize().determinant();
    }

    /** Обратная матрица. При численном вырождении или переполнении float — ArithmeticException. */
    public Matrix3f inverse() {
        return new Matrix3f(data.factorize().inverse());
    }

    /** Решает A x = rhs. Для несовместной или неопределённой системы, а также
     * при численном вырождении или переполнении float выбрасывает ArithmeticException. */
    public Vector3f solve(Vector3f rhs) {
        float[] column = {rhs.x, rhs.y, rhs.z};
        float[] x = data.factorize().solve(column);
        return new Vector3f(x[0], x[1], x[2]);
    }

    public Matrix3f transpose() {
        return new Matrix3f(data.transpose());
    }
}
