package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Matrix3fEliminationTest {
    private static final float[][] ROWS = {
            {0, 2, 1},
            {1, -1, 3},
            {2, 1, -1}
    };
    private final Matrix3f matrix = new Matrix3f(ROWS);

    private static Matrix3f diagonal(float... entries) {
        float[][] rows = new float[3][3];
        for (int i = 0; i < 3; i++) {
            rows[i][i] = entries[i];
        }
        return new Matrix3f(rows);
    }

    private static void assertVector(Vector3f expected, Vector3f actual) {
        assertEquals(expected.x, actual.x, 4 * Math.ulp(expected.x));
        assertEquals(expected.y, actual.y, 4 * Math.ulp(expected.y));
        assertEquals(expected.z, actual.z, 4 * Math.ulp(expected.z));
    }

    private static void assertIdentity(Matrix3f product) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(i == j ? 1f : 0f, product.get(i, j), 3 * Math.ulp(1f));
            }
        }
    }

    @Test
    void determinantAccountsForRowSwaps() {
        assertEquals(1, Matrix3f.identity().determinant());
        assertEquals(0, Matrix3f.zero().determinant());
        assertEquals(-6, diagonal(-2, 0.5f, 6).determinant());
        assertEquals(17, matrix.determinant(), 1e-12);
        float[][] swapped = ROWS.clone();
        swapped[0] = ROWS[1];
        swapped[1] = ROWS[0];
        assertEquals(-17, new Matrix3f(swapped).determinant(), 1e-12);
    }

    @Test
    void inverseMatchesCofactorsAndBothProducts() {
        Matrix3f inverse = matrix.inverse();
        int[][] adjugate = {
                {-2, 3, 7},
                {7, -2, 1},
                {3, 4, -2}
        };
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                float expected = adjugate[i][j] / 17f;
                assertEquals(expected, inverse.get(i, j), Math.ulp(expected));
            }
        }
        assertIdentity(matrix.multiply(inverse));
        assertIdentity(inverse.multiply(matrix));
    }

    @Test
    void solvesPivotedSystemAndPreservesInputs() {
        Vector3f rhs = new Vector3f(-1, 11.5f, -4);
        Vector3f solution = matrix.solve(rhs);
        assertVector(new Vector3f(0.5f, -2, 3), solution);
        assertVector(rhs, matrix.multiply(solution));
        matrix.determinant();
        matrix.inverse();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(ROWS[i][j], matrix.get(i, j));
            }
        }
        assertVector(new Vector3f(-1, 11.5f, -4), rhs);
    }

    @Test
    void solvesIndependentRightHandSidesAfterRejectedInput() {
        Vector3f first = matrix.solve(new Vector3f(0, 8, -1));
        assertThrows(IllegalArgumentException.class, () -> matrix.solve(new Vector3f(0, Float.NaN, 0)));
        Vector3f second = matrix.solve(new Vector3f(3, -6, 1));

        assertVector(new Vector3f(1, -1, 2), first);
        assertVector(new Vector3f(-1, 2, -1), second);
    }

    @Test
    void rejectsBothKindsOfSingularSystem() {
        float[][] rows = ROWS.clone();
        rows[1] = ROWS[0];
        Matrix3f singular = new Matrix3f(rows);
        assertEquals(0, singular.determinant());
        assertThrows(ArithmeticException.class, singular::inverse);
        assertThrows(ArithmeticException.class, () -> singular.solve(new Vector3f(0, 1, 0)));
        assertThrows(ArithmeticException.class, () -> singular.solve(new Vector3f(0, 0, 0)));
    }

    @Test
    void uniformScaleDoesNotChangeRank() {
        for (int exponent : new int[]{-100, 100}) {
            float s = Math.scalb(1f, exponent);
            Matrix3f scaled = diagonal(s, s, s);
            assertEquals(Math.scalb(1.0, 3 * exponent), scaled.determinant());
            assertEquals(1f / s, scaled.inverse().get(0, 0));
            assertVector(new Vector3f(1, -1, 2), scaled.solve(new Vector3f(s, -s, 2 * s)));
        }
    }

    @Test
    void acceptsIndependentRowsOfVeryDifferentScales() {
        float small = Math.scalb(1f, -100);
        float large = Math.scalb(1f, 100);
        Matrix3f mixed = diagonal(small, large, -1);
        assertEquals(-1, mixed.determinant());
        assertIdentity(mixed.multiply(mixed.inverse()));
    }

    @Test
    void acceptsIndependentColumnsOfVeryDifferentScales() {
        float small = Math.scalb(1f, -80);
        Matrix3f upper = new Matrix3f(new float[][]{{small, 1, 0}, {0, 1, 0}, {0, 0, 1}});
        assertEquals((double) small, upper.determinant());
        assertIdentity(upper.multiply(upper.inverse()));
        assertVector(new Vector3f(-1 / small, 1, 2), upper.solve(new Vector3f(0, 1, 2)));
    }

    @Test
    void detectsDependentRowsAfterRoundoff() {
        Matrix3f singular = new Matrix3f(new float[][]{{3, -4, 11}, {8, -11, -10}, {19, -26, -9}});
        assertEquals(0, singular.determinant());
        assertThrows(ArithmeticException.class, singular::inverse);
        assertThrows(ArithmeticException.class, () -> singular.solve(new Vector3f(1, 2, 3)));
    }

    @Test
    void resolvesDifferenceOfOneFloatUlp() {
        float[][] rows = new float[3][3];
        for (int i = 0; i < 3; i++) {
            rows[i][i] = 1;
        }
        rows[0][1] = 1;
        rows[1][0] = 1;
        rows[1][1] = Math.nextUp(1f);
        Matrix3f close = new Matrix3f(rows);
        assertEquals(Math.ulp(1f), close.determinant());
        assertVector(new Vector3f(-1, 1, 0), close.solve(new Vector3f(0, Math.ulp(1f), 0)));
    }

    @Test
    void rejectsNonFiniteInputsAndFloatOverflow() {
        for (float invalid : new float[]{Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY}) {
            Matrix3f bad = diagonal(1, invalid, 1);
            assertThrows(IllegalArgumentException.class, bad::determinant);
            assertThrows(IllegalArgumentException.class, bad::inverse);
            assertThrows(IllegalArgumentException.class, () -> bad.solve(new Vector3f(1, 1, 1)));
            assertThrows(IllegalArgumentException.class, () -> matrix.solve(new Vector3f(invalid, 0, 0)));
        }
        Matrix3f tinyPivot = diagonal(Float.MIN_VALUE, 1, 1);
        assertEquals((double) Float.MIN_VALUE, tinyPivot.determinant());
        assertThrows(ArithmeticException.class, tinyPivot::inverse);
        assertThrows(ArithmeticException.class, () -> tinyPivot.solve(new Vector3f(1, 0, 0)));
    }
}
