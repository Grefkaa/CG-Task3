package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vector4fTest {
    private static final double EPS = 1e-6;
    private final Vector4f a = new Vector4f(3, -4, 2, -1);
    private final Vector4f b = new Vector4f(-2, 1, 5, 3);
    private final Vector4f zero = new Vector4f(0, 0, 0, 0);

    private static void assertVector(double x, double y, double z, double w, Vector4f actual) {
        assertEquals(x, actual.x, EPS, "x");
        assertEquals(y, actual.y, EPS, "y");
        assertEquals(z, actual.z, EPS, "z");
        assertEquals(w, actual.w, EPS, "w");
    }

    @Test
    void addsAndSubtractsComponentwise() {
        assertVector(1, -3, 7, 2, a.add(b));
        assertVector(5, -5, -3, -4, a.subtract(b));
        assertVector(0, 0, 0, 0, a.subtract(a));
        assertVector(3, -4, 2, -1, a.add(zero));
    }

    @Test
    void scalesEveryComponent() {
        assertVector(-1.5, 2, -1, 0.5, a.multiply(-0.5f));
        assertVector(-1.5, 2, -1, 0.5, a.divide(-2));
        assertVector(0, 0, 0, 0, a.multiply(0));
    }

    @Test
    void rejectsBothSignsOfZeroDivisor() {
        assertThrows(ArithmeticException.class, () -> a.divide(0.0f));
        assertThrows(ArithmeticException.class, () -> zero.divide(-0.0f));
    }

    @Test
    void computesDotProductAndLength() {
        assertEquals(-3, a.dot(b), EPS);
        assertEquals(0, a.dot(zero), EPS);
        assertEquals(Math.sqrt(30), a.length(), EPS);
        assertEquals(0, zero.length(), EPS);
    }

    @Test
    void normalizesWithoutChangingDirection() {
        double norm = Math.sqrt(30);
        Vector4f unit = a.normalize();
        assertVector(3 / norm, -4 / norm, 2 / norm, -1 / norm, unit);
        assertEquals(1, unit.length(), EPS);
    }

    @Test
    void handlesSubnormalAndLargeFiniteCoordinates() {
        Vector4f tiny = new Vector4f(Float.MIN_VALUE, 0, 0, 0);
        assertEquals((double) Float.MIN_VALUE, tiny.length());
        assertVector(1, 0, 0, 0, tiny.divide(Float.MIN_VALUE));
        assertVector(1, 0, 0, 0, tiny.normalize());

        Vector4f large = new Vector4f(Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
        double expectedLength = Math.sqrt(4) * Float.MAX_VALUE;
        assertEquals(expectedLength, large.length(), expectedLength * 1e-14);
        assertEquals(1, large.normalize().length(), EPS);
    }

    @Test
    void rejectsNormalizationWithUndefinedDirection() {
        assertThrows(ArithmeticException.class, zero::normalize);
        for (float value : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            Vector4f vector = new Vector4f(0, 0, 0, value);
            assertThrows(ArithmeticException.class, vector::normalize);
        }
    }
}
