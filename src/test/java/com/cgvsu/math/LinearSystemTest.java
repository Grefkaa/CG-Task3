package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LinearSystemTest {
    @Test
    void undoesQuarterTurnAroundZ() {
        Matrix3f rotation = new Matrix3f(new float[][]{
                {0, -1, 0},
                {1, 0, 0},
                {0, 0, 1}
        });
        assertSolution(rotation, new Vector3f(-2, 1, 3), new Vector3f(1, 2, 3));
    }

    @Test
    void undoesTranslationOfPointAndPreservesDirection() {
        Matrix4f translation = new Matrix4f(new float[][]{
                {1, 0, 0, 3},
                {0, 1, 0, 1},
                {0, 0, 1, -2},
                {0, 0, 0, 1}
        });
        assertSolution(translation, new Vector4f(4, 3, 1, 1), new Vector4f(1, 2, 3, 1));
        Vector4f direction = new Vector4f(4, 3, 1, 0);
        assertSolution(translation, direction, direction);
    }

    private static <V> void assertSolution(LinearSystem<V> system, V rhs, V expected) {
        V solution = system.solve(rhs);
        assertEquals(expected, solution);
        assertEquals(rhs, system.multiply(solution));
    }
}
