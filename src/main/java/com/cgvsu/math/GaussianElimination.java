package com.cgvsu.math;

final class GaussianElimination {
    private final double[][] lu;
    private final int[] permutation;
    private int sign = 1;

    GaussianElimination(float[][] rows) {
        int n = rows.length;
        lu = new double[n][n];
        permutation = new int[n];
        double[] scale = new double[n];
        for (int i = 0; i < n; i++) {
            permutation[i] = i;
            for (int j = 0; j < n; j++) {
                lu[i][j] = finite(rows[i][j]);
                scale[i] = Math.max(scale[i], Math.abs(lu[i][j]));
            }
        }

        double[] columnScale = new double[n];
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (scale[i] != 0) {
                    columnScale[k] = Math.max(columnScale[k], Math.abs(rows[i][k]) / scale[i]);
                }
            }
            int pivot = findPivotRow(k, scale);
            if (pivot < 0) {
                sign = 0;
                return;
            }
            if (pivot != k) {
                swapRows(k, pivot);
            }

            for (int i = k + 1; i < n; i++) {
                lu[i][k] /= lu[k][k];
                for (int j = k + 1; j < n; j++) {
                    lu[i][j] -= lu[i][k] * lu[k][j];
                }
            }
        }
        if (isNumericallySingular(scale, columnScale)) {
            sign = 0;
        }
    }

    private int findPivotRow(int column, double[] rowScales) {
        int pivot = -1;
        double bestRatio = 0;
        for (int row = column; row < lu.length; row++) {
            double scale = rowScales[permutation[row]];
            double ratio = scale == 0 ? 0 : Math.abs(lu[row][column]) / scale;
            if (ratio > bestRatio) {
                bestRatio = ratio;
                pivot = row;
            }
        }
        return pivot;
    }

    private void swapRows(int first, int second) {
        double[] row = lu[first];
        lu[first] = lu[second];
        lu[second] = row;
        int index = permutation[first];
        permutation[first] = permutation[second];
        permutation[second] = index;
        sign = -sign;
    }

    private boolean isNumericallySingular(double[] rowScale, double[] columnScale) {
        int n = lu.length;
        double[] error = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double residual = n * Math.ulp(1.0) * rowScale[permutation[i]];
            for (int j = i + 1; j < n; j++) {
                residual += Math.abs(lu[i][j]) * error[j];
            }
            error[i] = residual / Math.abs(lu[i][i]);
            if (error[i] * columnScale[i] >= 1) {
                return true;
            }
        }
        return false;
    }

    double determinant() {
        if (sign == 0) {
            return 0;
        }
        double product = sign;
        for (int i = 0; i < lu.length; i++) {
            product *= lu[i][i];
        }
        return product;
    }

    float[] solve(float[] rhs) {
        int n = lu.length;
        double[] x = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = finite(rhs[permutation[i]]);
        }
        if (sign == 0) {
            throw new ArithmeticException("Matrix is singular to working precision");
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < i; j++) {
                x[i] -= lu[i][j] * x[j];
            }
        }
        float[] result = new float[n];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = i + 1; j < n; j++) {
                x[i] -= lu[i][j] * x[j];
            }
            x[i] /= lu[i][i];
            result[i] = (float) x[i];
            if (!Float.isFinite(result[i])) {
                throw new ArithmeticException("Result exceeds finite float range");
            }
        }
        return result;
    }

    float[][] inverse() {
        int n = lu.length;
        float[][] result = new float[n][n];
        for (int j = 0; j < n; j++) {
            float[] basis = new float[n];
            basis[j] = 1;
            float[] column = solve(basis);
            for (int i = 0; i < n; i++) {
                result[i][j] = column[i];
            }
        }
        return result;
    }

    private static double finite(float value) {
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException("Expected finite matrix and right-hand side entries");
        }
        return value;
    }
}
