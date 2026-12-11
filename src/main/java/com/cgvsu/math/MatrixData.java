package com.cgvsu.math;

import java.util.Arrays;
import java.util.Objects;

final class MatrixData {
    private final float[][] rows;
    private GaussianElimination factorization;

    MatrixData(int size) {
        rows = new float[size][size];
    }

    MatrixData(int size, float[][] source) {
        Objects.requireNonNull(source, "rows");
        if (source.length != size) {
            throw new IllegalArgumentException("Expected " + size + " rows");
        }
        rows = new float[size][];
        for (int i = 0; i < size; i++) {
            float[] row = Objects.requireNonNull(source[i], "row " + i);
            if (row.length != size) {
                throw new IllegalArgumentException("Expected " + size + " elements in row " + i);
            }
            rows[i] = row.clone();
        }
    }

    static MatrixData identity(int size) {
        MatrixData result = new MatrixData(size);
        for (int i = 0; i < size; i++) {
            result.rows[i][i] = 1;
        }
        return result;
    }

    float get(int row, int column) {
        return rows[row][column];
    }

    boolean contentEquals(MatrixData other) {
        return Arrays.deepEquals(rows, other.rows);
    }

    int contentHashCode() {
        return Arrays.deepHashCode(rows);
    }

    @Override
    public String toString() {
        return Arrays.deepToString(rows);
    }

    MatrixData add(MatrixData other) {
        MatrixData result = new MatrixData(rows.length);
        for (int i = 0; i < rows.length; i++) {
            for (int j = 0; j < rows.length; j++) {
                result.rows[i][j] = rows[i][j] + other.rows[i][j];
            }
        }
        return result;
    }

    MatrixData subtract(MatrixData other) {
        MatrixData result = new MatrixData(rows.length);
        for (int i = 0; i < rows.length; i++) {
            for (int j = 0; j < rows.length; j++) {
                result.rows[i][j] = rows[i][j] - other.rows[i][j];
            }
        }
        return result;
    }

    float[] multiply(float[] vector) {
        float[] result = new float[rows.length];
        for (int i = 0; i < rows.length; i++) {
            double sum = 0;
            for (int j = 0; j < rows.length; j++) {
                sum += (double) rows[i][j] * vector[j];
            }
            result[i] = (float) sum;
        }
        return result;
    }

    MatrixData multiply(MatrixData other) {
        MatrixData result = new MatrixData(rows.length);
        for (int i = 0; i < rows.length; i++) {
            for (int j = 0; j < rows.length; j++) {
                double sum = 0;
                for (int k = 0; k < rows.length; k++) {
                    sum += (double) rows[i][k] * other.rows[k][j];
                }
                result.rows[i][j] = (float) sum;
            }
        }
        return result;
    }

    synchronized GaussianElimination factorize() {
        if (factorization == null) {
            factorization = new GaussianElimination(rows);
        }
        return factorization;
    }

    MatrixData transpose() {
        MatrixData result = new MatrixData(rows.length);
        for (int i = 0; i < rows.length; i++) {
            for (int j = 0; j < rows.length; j++) {
                result.rows[j][i] = rows[i][j];
            }
        }
        return result;
    }
}
