package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class Matrix3fTest {
    private static final float[][] LEFT = new float[][]{
            {1, -2, 0.5f},
            {3, 0, -1},
            {2, 1, -3}
    };
    private static final float[][] RIGHT = new float[][]{
            {0, 1, -1},
            {-2, 0.5f, 3},
            {1, 4, 0}
    };

    private final Matrix3f left = new Matrix3f(LEFT);
    private final Matrix3f right = new Matrix3f(RIGHT);

    private static void assertMatrix(float[][] expected, Matrix3f actual) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                float value = expected[i][j];
                assertEquals(value, actual.get(i, j), Math.ulp(value), "row " + i + ", column " + j);
            }
        }
    }

    @Test
    void printsEntriesInRowOrder() {
        assertEquals("[[1.0, -2.0, 0.5], [3.0, 0.0, -1.0], "
                + "[2.0, 1.0, -3.0]]", left.toString());
    }

    @Test
    void equalMatricesShareACollectionKeyAfterFactorization() {
        Matrix3f copy = new Matrix3f(LEFT);
        HashSet<Matrix3f> keys = new HashSet<>();
        keys.add(left);
        left.determinant();
        assertEquals(left, copy);
        assertEquals(left.hashCode(), copy.hashCode());
        assertTrue(keys.contains(copy));
        assertFalse(keys.add(copy));

        float[][] changed = LEFT.clone();
        changed[0] = LEFT[0].clone();
        changed[0][0] = Math.nextUp(changed[0][0]);
        assertNotEquals(left, new Matrix3f(changed));
        assertNotEquals(left, Matrix4f.zero());
        assertNotEquals(left, null);
    }

    @Test
    void constructorCopiesOuterArrayAndRows() {
        float[][] input = new float[3][3];
        input[0][1] = -1.5f;
        Matrix3f matrix = new Matrix3f(input);
        input[0][1] = 9;
        input[0] = new float[3];
        assertEquals(-1.5f, matrix.get(0, 1));
    }

    @Test
    void addsAndSubtractsWithoutChangingOperands() {
        assertMatrix(new float[][]{
                {1, -1, -0.5f},
                {1, 0.5f, 2},
                {3, 5, -3}
        }, left.add(right));
        assertMatrix(new float[][]{
                {1, -3, 1.5f},
                {5, -0.5f, -4},
                {1, -3, -3}
        }, left.subtract(right));
        assertMatrix(LEFT, left);
        assertMatrix(RIGHT, right);
    }

    @Test
    void multipliesColumnVectorByRows() {
        Vector3f vector = new Vector3f(2, -1, 0.5f);
        Vector3f result = left.multiply(vector);
        assertEquals(4.25f, result.x);
        assertEquals(5.5f, result.y);
        assertEquals(1.5f, result.z);
        assertMatrix(LEFT, left);
    }

    @Test
    void matrixProductsDependOnOperandOrder() {
        assertMatrix(new float[][]{
                {4.5f, 2, -7},
                {-1, -1, -3},
                {-5, -9.5f, 1}
        }, left.multiply(right));
        assertMatrix(new float[][]{
                {1, -1, 2},
                {5.5f, 7, -10.5f},
                {13, -2, -3.5f}
        }, right.multiply(left));
        assertMatrix(LEFT, left);
        assertMatrix(RIGHT, right);
    }

    @Test
    void identityAndZeroWorkOnEitherSide() {
        Matrix3f identity = Matrix3f.identity();
        Matrix3f zero = Matrix3f.zero();
        float[][] zeros = new float[3][3];
        assertMatrix(new float[][]{
                {1, 0, 0},
                {0, 1, 0},
                {0, 0, 1}
        }, identity);
        assertMatrix(zeros, zero);
        assertMatrix(LEFT, identity.multiply(left));
        assertMatrix(LEFT, left.multiply(identity));
        assertMatrix(zeros, zero.multiply(left));
        assertMatrix(zeros, left.multiply(zero));
    }

    @Test
    void transposeExchangesRowsAndColumns() {
        Matrix3f transposed = left.transpose();
        assertMatrix(new float[][]{
                {1, 3, 2},
                {-2, 0, 1},
                {0.5f, -1, -3}
        }, transposed);
        assertMatrix(LEFT, transposed.transpose());
        assertMatrix(LEFT, left);
    }

    @Test
    void productsPreserveSmallTermBeforeFinalRounding() {
        float[][] rows = new float[3][3];
        rows[0] = new float[]{16777216, 1, -16777216};
        Matrix3f matrix = new Matrix3f(rows);
        Vector3f ones = new Vector3f(1, 1, 1);
        assertEquals(1f, matrix.multiply(ones).x);
        float[][] column = new float[3][3];
        for (float[] row : column) {
            row[0] = 1;
        }
        assertEquals(1f, matrix.multiply(new Matrix3f(column)).get(0, 0));
    }

    @Test
    void rejectsMalformedRows() {
        assertThrows(NullPointerException.class, () -> new Matrix3f(null));
        assertThrows(IllegalArgumentException.class, () -> new Matrix3f(new float[2][3]));
        assertThrows(IllegalArgumentException.class, () -> new Matrix3f(new float[4][3]));
        float[][] rows = new float[3][3];
        rows[1] = null;
        assertThrows(NullPointerException.class, () -> new Matrix3f(rows));
        rows[1] = new float[2];
        assertThrows(IllegalArgumentException.class, () -> new Matrix3f(rows));
        rows[1] = new float[4];
        assertThrows(IllegalArgumentException.class, () -> new Matrix3f(rows));
    }

    @Test
    void rejectsInvalidIndicesAndNullOperands() {
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(3, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> left.get(0, 3));
        assertThrows(NullPointerException.class, () -> left.add(null));
        assertThrows(NullPointerException.class, () -> left.subtract(null));
        assertThrows(NullPointerException.class, () -> left.multiply((Vector3f) null));
        assertThrows(NullPointerException.class, () -> left.multiply((Matrix3f) null));
    }
}
