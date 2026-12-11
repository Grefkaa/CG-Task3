package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class Vector2fTest {
    private static final double EPS = 1e-6;
    private final Vector2f a = new Vector2f(3, -4);
    private final Vector2f b = new Vector2f(-2, 1);
    private final Vector2f zero = new Vector2f(0, 0);

    private static void assertVector(double x, double y, Vector2f actual) {
        assertEquals(x, actual.x, EPS, "x");
        assertEquals(y, actual.y, EPS, "y");
    }

    @Test
    void addsAndSubtractsComponentwise() {
        assertVector(1, -3, a.add(b));
        assertVector(5, -5, a.subtract(b));
        assertVector(0, 0, a.subtract(a));
        assertVector(3, -4, a.add(zero));
    }

    @Test
    void scalesEveryComponent() {
        assertVector(-1.5, 2, a.multiply(-0.5f));
        assertVector(-1.5, 2, a.divide(-2));
        assertVector(0, 0, a.multiply(0));
    }

    @Test
    void rejectsBothSignsOfZeroDivisor() {
        assertThrows(ArithmeticException.class, () -> a.divide(0.0f));
        assertThrows(ArithmeticException.class, () -> zero.divide(-0.0f));
    }

    @Test
    void computesDotProductAndLength() {
        assertEquals(-10, a.dot(b), EPS);
        assertEquals(0, a.dot(zero), EPS);
        assertEquals(5, a.length(), EPS);
        assertEquals(0, zero.length(), EPS);
    }

    @Test
    void normalizesWithoutChangingDirection() {
        double norm = 5;
        Vector2f unit = a.normalize();
        assertVector(3 / norm, -4 / norm, unit);
        assertEquals(1, unit.length(), EPS);
    }

    @Test
    void handlesSubnormalAndLargeFiniteCoordinates() {
        Vector2f tiny = new Vector2f(Float.MIN_VALUE, 0);
        assertEquals((double) Float.MIN_VALUE, tiny.length());
        assertVector(1, 0, tiny.divide(Float.MIN_VALUE));
        assertVector(1, 0, tiny.normalize());

        Vector2f large = new Vector2f(Float.MAX_VALUE, Float.MAX_VALUE);
        double expectedLength = Math.sqrt(2) * Float.MAX_VALUE;
        assertEquals(expectedLength, large.length(), expectedLength * 1e-14);
        assertEquals(1, large.normalize().length(), EPS);
    }

    @Test
    void rejectsNormalizationWithUndefinedDirection() {
        assertThrows(ArithmeticException.class, zero::normalize);
        for (float value : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            Vector2f vector = new Vector2f(0, value);
            assertThrows(ArithmeticException.class, vector::normalize);
        }
    }

    @Test
    void displaysComponentsInOrder() {
        assertEquals("(3.0, -4.0)", a.toString());
    }

    @Test
    void exactEqualityWorksWithObjectAndHashCollections() {
        Object copy = new Vector2f(3, -4);
        assertEquals(a, copy);
        assertEquals(copy, a);
        assertEquals(a.hashCode(), copy.hashCode());
        HashSet<Vector2f> keys = new HashSet<>();
        keys.add(a);
        assertTrue(keys.contains(copy));

        assertNotEquals(a, null);
        assertNotEquals(a, "vector");
        assertNotEquals(zero, new Vector2f(1, 0));
        assertNotEquals(zero, new Vector2f(0, 1));
        assertNotEquals(zero, new Vector2f(-0.0f, 0));
        assertEquals(new Vector2f(Float.NaN, 0), new Vector2f(Float.intBitsToFloat(0x7fc00001), 0));
    }

    @Test
    void comparesEachCoordinateWithinAnExplicitTolerance() {
        double tolerance = 1e-7f;
        Vector2f near = new Vector2f(0, 1e-8f);
        assertNotEquals(zero, near);
        assertTrue(zero.approximatelyEquals(near, tolerance));
        assertTrue(near.approximatelyEquals(zero, tolerance));
        assertFalse(near.approximatelyEquals(zero, tolerance / 100));
        assertTrue(zero.approximatelyEquals(new Vector2f(-0.0f, 0), tolerance));
        assertFalse(zero.approximatelyEquals(new Vector2f(1e-7f, 0), tolerance));
        assertFalse(zero.approximatelyEquals(new Vector2f(0, 1e-7f), tolerance));
        assertFalse(zero.approximatelyEquals(null, tolerance));
        for (float value : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            Vector2f nonFinite = new Vector2f(value, 0);
            assertEquals(nonFinite, new Vector2f(value, 0));
            assertFalse(nonFinite.approximatelyEquals(nonFinite, tolerance));
        }

        for (double invalid : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> zero.approximatelyEquals(near, invalid));
        }
    }
}
