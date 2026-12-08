package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vector3fTest {
    private static final double EPS = 1e-6;
    private final Vector3f a = new Vector3f(3, -4, 2);
    private final Vector3f b = new Vector3f(-2, 1, 5);
    private final Vector3f zero = new Vector3f(0, 0, 0);

    private static void assertVector(double x, double y, double z, Vector3f actual) {
        assertEquals(x, actual.x, EPS, "x");
        assertEquals(y, actual.y, EPS, "y");
        assertEquals(z, actual.z, EPS, "z");
    }

    @Test
    void addsAndSubtractsComponentwise() {
        assertVector(1, -3, 7, a.add(b));
        assertVector(5, -5, -3, a.subtract(b));
        assertVector(0, 0, 0, a.subtract(a));
        assertVector(3, -4, 2, a.add(zero));
    }

    @Test
    void scalesEveryComponent() {
        assertVector(-1.5, 2, -1, a.multiply(-0.5f));
        assertVector(-1.5, 2, -1, a.divide(-2));
        assertVector(0, 0, 0, a.multiply(0));
    }

    @Test
    void rejectsBothSignsOfZeroDivisor() {
        assertThrows(ArithmeticException.class, () -> a.divide(0.0f));
        assertThrows(ArithmeticException.class, () -> zero.divide(-0.0f));
    }

    @Test
    void computesDotProductAndLength() {
        assertEquals(0, a.dot(b), EPS);
        assertEquals(0, a.dot(zero), EPS);
        assertEquals(Math.sqrt(29), a.length(), EPS);
        assertEquals(0, zero.length(), EPS);
    }

    @Test
    void normalizesWithoutChangingDirection() {
        double norm = Math.sqrt(29);
        Vector3f unit = a.normalize();
        assertVector(3 / norm, -4 / norm, 2 / norm, unit);
        assertEquals(1, unit.length(), EPS);
    }

    @Test
    void handlesSubnormalAndLargeFiniteCoordinates() {
        Vector3f tiny = new Vector3f(Float.MIN_VALUE, 0, 0);
        assertEquals((double) Float.MIN_VALUE, tiny.length());
        assertVector(1, 0, 0, tiny.divide(Float.MIN_VALUE));
        assertVector(1, 0, 0, tiny.normalize());

        Vector3f large = new Vector3f(Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
        double expectedLength = Math.sqrt(3) * Float.MAX_VALUE;
        assertEquals(expectedLength, large.length(), expectedLength * 1e-14);
        assertEquals(1, large.normalize().length(), EPS);
    }

    @Test
    void rejectsNormalizationWithUndefinedDirection() {
        assertThrows(ArithmeticException.class, zero::normalize);
        for (float value : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            Vector3f vector = new Vector3f(0, 0, value);
            assertThrows(ArithmeticException.class, vector::normalize);
        }
    }

    @Test
    void crossProductUsesRightHandRule() {
        assertVector(-22, -19, -5, a.cross(b));
        assertVector(22, 19, 5, b.cross(a));
        assertVector(0, 0, 0, a.cross(a));
        assertVector(0, 0, 0, a.cross(zero));
    }

    @Test
    void preservesDifferenceBetweenNearlyEqualProducts() {
        // 8193 × 8191 = 8192² − 1. При умножении во float разность теряется.
        Vector3f first = new Vector3f(8193, 8192, 0);
        assertEquals(-1.0, first.dot(new Vector3f(8191, -8192, 0)));
        assertVector(0, 0, -1, first.cross(new Vector3f(8192, 8191, 0)));
    }

    @Test
    void preservesStarterComparisonTolerance() {
        assertFalse(zero.equals(null));
        assertFalse(zero.equals(new Vector3f(-1, 0, 0)));
        assertFalse(zero.equals(new Vector3f(0, -1, 0)));
        assertTrue(zero.equals(new Vector3f(0, 0, 1e-8f)));
        assertFalse(zero.equals(new Vector3f(0, 0, 1e-7f)));
    }
}
