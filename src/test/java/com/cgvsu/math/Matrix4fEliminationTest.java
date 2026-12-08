package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Matrix4fEliminationTest {
    private static final float[][] ROWS = {
            {0, 2, 1, -1},
            {1, -1, 3, 2},
            {2, 1, -1, 0},
            {1, 3, 2, -2}
    };
    private final Matrix4f matrix = new Matrix4f(ROWS);

    private static Matrix4f diagonal(float... entries) {
        float[][] rows = new float[4][4];
        for (int i = 0; i < 4; i++) {
            rows[i][i] = entries[i];
        }
        return new Matrix4f(rows);
    }

    private static void assertVector(Vector4f expected, Vector4f actual) {
        assertEquals(expected.x, actual.x, 4 * Math.ulp(expected.x));
        assertEquals(expected.y, actual.y, 4 * Math.ulp(expected.y));
        assertEquals(expected.z, actual.z, 4 * Math.ulp(expected.z));
        assertEquals(expected.w, actual.w, 4 * Math.ulp(expected.w));
    }

    private static void assertIdentity(Matrix4f product) {
        // Произведение использует уже округлённые до float столбцы обратной матрицы.
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(i == j ? 1f : 0f, product.get(i, j), 4 * Math.ulp(1f));
            }
        }
    }

    @Test
    void determinantAccountsForRowSwaps() {
        assertEquals(1, Matrix4f.identity().determinant());
        assertEquals(0, Matrix4f.zero().determinant());
        assertEquals(-24, diagonal(-2, 0.5f, 6, 4).determinant());
        assertEquals(-19, matrix.determinant(), 1e-12);
        float[][] swapped = ROWS.clone();
        swapped[0] = ROWS[1];
        swapped[1] = ROWS[0];
        assertEquals(19, new Matrix4f(swapped).determinant(), 1e-12);
    }

    @Test
    void inverseMatchesCofactorsAndBothProducts() {
        Matrix4f inverse = matrix.inverse();
        // Присоединённая матрица, вычисленная по алгебраическим дополнениям.
        int[][] adjugate = {
                {14, -1, -5, -8},
                {-24, -1, -5, 11},
                {4, -3, 4, -5},
                {-25, -5, -6, 17}
        };
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                float expected = adjugate[i][j] / -19f;
                assertEquals(expected, inverse.get(i, j), Math.ulp(expected));
            }
        }
        assertIdentity(matrix.multiply(inverse));
        assertIdentity(inverse.multiply(matrix));
    }

    @Test
    void solvesPivotedSystemAndPreservesInputs() {
        Vector4f rhs = new Vector4f(-2.5f, 14.5f, -4, -2.5f);
        Vector4f solution = matrix.solve(rhs);
        assertVector(new Vector4f(0.5f, -2, 3, 1.5f), solution);
        assertVector(rhs, matrix.multiply(solution));
        matrix.determinant();
        matrix.inverse();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(ROWS[i][j], matrix.get(i, j));
            }
        }
        assertVector(new Vector4f(-2.5f, 14.5f, -4, -2.5f), rhs);
    }

    @Test
    void rejectsBothKindsOfSingularSystem() {
        float[][] rows = ROWS.clone();
        rows[1] = ROWS[0];
        Matrix4f singular = new Matrix4f(rows);
        assertEquals(0, singular.determinant());
        assertThrows(ArithmeticException.class, singular::inverse);
        // Одинаковые левые части строк 0 и 1: разные правые части несовместны.
        assertThrows(ArithmeticException.class, () -> singular.solve(new Vector4f(0, 1, 0, 0)));
        assertThrows(ArithmeticException.class, () -> singular.solve(new Vector4f(0, 0, 0, 0)));
    }

    @Test
    void uniformScaleDoesNotChangeRank() {
        for (int exponent : new int[]{-100, 100}) {
            float s = Math.scalb(1f, exponent);
            Matrix4f scaled = diagonal(s, s, s, s);
            assertEquals(Math.scalb(1.0, 4 * exponent), scaled.determinant());
            assertEquals(1f / s, scaled.inverse().get(0, 0));
            assertVector(new Vector4f(1, -1, 2, -2), scaled.solve(new Vector4f(s, -s, 2 * s, -2 * s)));
        }
    }

    @Test
    void acceptsIndependentRowsOfVeryDifferentScales() {
        float small = Math.scalb(1f, -100);
        float large = Math.scalb(1f, 100);
        Matrix4f mixed = diagonal(small, large, -1, 1);
        assertEquals(-1, mixed.determinant());
        assertIdentity(mixed.multiply(mixed.inverse()));
    }

    @Test
    void largeTranslationHasUnitDeterminant() {
        float shift = Math.scalb(1f, 80);
        Matrix4f translation = new Matrix4f(new float[][]{
                {1, 0, 0, shift},
                {0, 1, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        });
        assertEquals(1, translation.determinant());
        Matrix4f undo = translation.inverse();
        assertEquals(-shift, undo.get(0, 3));
        assertIdentity(translation.multiply(undo));
        assertVector(new Vector4f(0, 2, 3, 1), translation.solve(new Vector4f(shift, 2, 3, 1)));
    }

    @Test
    void resolvesDifferenceOfOneFloatUlp() {
        float[][] rows = new float[4][4];
        for (int i = 0; i < 4; i++) {
            rows[i][i] = 1;
        }
        rows[0][1] = 1;
        rows[1][0] = 1;
        rows[1][1] = Math.nextUp(1f);
        Matrix4f close = new Matrix4f(rows);
        assertEquals(Math.ulp(1f), close.determinant());
        assertVector(new Vector4f(-1, 1, 0, 0), close.solve(new Vector4f(0, Math.ulp(1f), 0, 0)));
    }

    @Test
    void rejectsNonFiniteInputsAndFloatOverflow() {
        for (float invalid : new float[]{Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY}) {
            Matrix4f bad = diagonal(1, invalid, 1, 1);
            assertThrows(IllegalArgumentException.class, bad::determinant);
            assertThrows(IllegalArgumentException.class, bad::inverse);
            assertThrows(IllegalArgumentException.class, () -> bad.solve(new Vector4f(1, 1, 1, 1)));
            assertThrows(IllegalArgumentException.class, () -> matrix.solve(new Vector4f(invalid, 0, 0, 0)));
        }
        Matrix4f tinyPivot = diagonal(Float.MIN_VALUE, 1, 1, 1);
        assertEquals((double) Float.MIN_VALUE, tinyPivot.determinant());
        assertThrows(ArithmeticException.class, tinyPivot::inverse);
        assertThrows(ArithmeticException.class, () -> tinyPivot.solve(new Vector4f(1, 0, 0, 0)));
    }
}
