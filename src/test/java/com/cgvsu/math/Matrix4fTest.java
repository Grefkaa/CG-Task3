package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class Matrix4fTest {
    private static final float[][] LEFT = new float[][]{
            {1, -2, 0.5f, 3},
            {3, 0, -1, -2},
            {2, 1, -3, 0.5f},
            {-1, 0.5f, 4, 1}
    };
    private static final float[][] RIGHT = new float[][]{
            {0, 1, -1, 2},
            {-2, 0.5f, 3, 1},
            {1, 4, 0, -3},
            {2, -1, 0.5f, -2}
    };

    private final Matrix4f left = new Matrix4f(LEFT);
    private final Matrix4f right = new Matrix4f(RIGHT);

    private static void assertMatrix(float[][] expected, Matrix4f actual) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                float value = expected[i][j];
                assertEquals(value, actual.get(i, j), Math.ulp(value), "row " + i + ", column " + j);
            }
        }
    }

    @Test
    void printsEntriesInRowOrder() {
        assertEquals("[[1.0, -2.0, 0.5, 3.0], [3.0, 0.0, -1.0, -2.0], "
                + "[2.0, 1.0, -3.0, 0.5], [-1.0, 0.5, 4.0, 1.0]]", left.toString());
    }

    @Test
    void equalMatricesShareACollectionKeyAfterFactorization() {
        Matrix4f copy = new Matrix4f(LEFT);
        HashSet<Matrix4f> keys = new HashSet<>();
        keys.add(left);
        left.determinant();
        assertEquals(left, copy);
        assertEquals(left.hashCode(), copy.hashCode());
        assertTrue(keys.contains(copy));
        assertFalse(keys.add(copy));

        float[][] changed = LEFT.clone();
        changed[0] = LEFT[0].clone();
        changed[0][0] = Math.nextUp(changed[0][0]);
        assertNotEquals(left, new Matrix4f(changed));
        assertNotEquals(left, Matrix3f.zero());
        assertNotEquals(left, null);
    }

    @Test
    void constructorCopiesOuterArrayAndRows() {
        float[][] input = new float[4][4];
        input[0][1] = -1.5f;
        Matrix4f matrix = new Matrix4f(input);
        input[0][1] = 9;
        input[0] = new float[4];
        assertEquals(-1.5f, matrix.get(0, 1));
    }

    @Test
    void addsAndSubtractsWithoutChangingOperands() {
        assertMatrix(new float[][]{
                {1, -1, -0.5f, 5},
                {1, 0.5f, 2, -1},
                {3, 5, -3, -2.5f},
                {1, -0.5f, 4.5f, -1}
        }, left.add(right));
        assertMatrix(new float[][]{
                {1, -3, 1.5f, 1},
                {5, -0.5f, -4, -3},
                {1, -3, -3, 3.5f},
                {-3, 1.5f, 3.5f, 3}
        }, left.subtract(right));
        assertMatrix(LEFT, left);
        assertMatrix(RIGHT, right);
    }

    @Test
    void multipliesColumnVectorByRows() {
        Vector4f vector = new Vector4f(2, -1, 0.5f, 3);
        Vector4f result = left.multiply(vector);
        assertEquals(13.25f, result.x);
        assertEquals(-0.5f, result.y);
        assertEquals(3, result.z);
        assertEquals(2.5f, result.w);
        assertMatrix(LEFT, left);
    }

    @Test
    void matrixProductsDependOnOperandOrder() {
        assertMatrix(new float[][]{
                {10.5f, -1, -5.5f, -7.5f},
                {-5, 1, -4, 13},
                {-4, -10, 1.25f, 13},
                {5, 14.25f, 3, -15.5f}
        }, left.multiply(right));
        assertMatrix(new float[][]{
                {-1, 0, 10, -0.5f},
                {4.5f, 7.5f, -6.5f, -4.5f},
                {16, -3.5f, -15.5f, -8},
                {2, -4.5f, -7.5f, 6.25f}
        }, right.multiply(left));
        assertMatrix(LEFT, left);
        assertMatrix(RIGHT, right);
    }

    @Test
    void identityAndZeroWorkOnEitherSide() {
        Matrix4f identity = Matrix4f.identity();
        Matrix4f zero = Matrix4f.zero();
        float[][] zeros = new float[4][4];
        assertMatrix(new float[][]{
                {1, 0, 0, 0},
                {0, 1, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        }, identity);
        assertMatrix(zeros, zero);
        assertMatrix(LEFT, identity.multiply(left));
        assertMatrix(LEFT, left.multiply(identity));
        assertMatrix(zeros, zero.multiply(left));
        assertMatrix(zeros, left.multiply(zero));
    }

    @Test
    void transposeExchangesRowsAndColumns() {
        Matrix4f transposed = left.transpose();
        assertMatrix(new float[][]{
                {1, 3, 2, -1},
                {-2, 0, 1, 0.5f},
                {0.5f, -1, -3, 4},
                {3, -2, 0.5f, 1}
        }, transposed);
        assertMatrix(LEFT, transposed.transpose());
        assertMatrix(LEFT, left);
    }

    @Test
    void productsPreserveSmallTermBeforeFinalRounding() {
        float[][] rows = new float[4][4];
        rows[0] = new float[]{16777216, 1, -16777216, 0};
        Matrix4f matrix = new Matrix4f(rows);
        Vector4f ones = new Vector4f(1, 1, 1, 1);
        assertEquals(1f, matrix.multiply(ones).x);
        float[][] column = new float[4][4];
        for (float[] row : column) {
            row[0] = 1;
        }
        assertEquals(1f, matrix.multiply(new Matrix4f(column)).get(0, 0));
    }

    @Test
    void rejectsMalformedRows() {
        assertThrows(NullPointerException.class, () -> new Matrix4f(null));
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(new float[3][4]));
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(new float[5][4]));
        float[][] rows = new float[4][4];
        rows[1] = null;
        assertThrows(NullPointerException.class, () -> new Matrix4f(rows));
        rows[1] = new float[3];
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(rows));
        rows[1] = new float[5];
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(rows));
    }

    @Test
    void rejectsInvalidIndicesAndNullOperands() {
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(4, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(0, 4));
        assertThrows(NullPointerException.class, () -> left.add(null));
        assertThrows(NullPointerException.class, () -> left.subtract(null));
        assertThrows(NullPointerException.class, () -> left.multiply((Vector4f) null));
        assertThrows(NullPointerException.class, () -> left.multiply((Matrix4f) null));
    }
}
