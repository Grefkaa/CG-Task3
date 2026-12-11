package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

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

    @Test
    void displaysComponentsInOrder() {
        assertEquals("(3.0, -4.0, 2.0, -1.0)", a.toString());
    }

    @Test
    void exactEqualityWorksWithObjectAndHashCollections() {
        Object copy = new Vector4f(3, -4, 2, -1);
        assertEquals(a, copy);
        assertEquals(copy, a);
        assertEquals(a.hashCode(), copy.hashCode());
        HashSet<Vector4f> keys = new HashSet<>();
        keys.add(a);
        assertTrue(keys.contains(copy));

        assertNotEquals(a, null);
        assertNotEquals(a, "vector");
        assertNotEquals(zero, new Vector4f(1, 0, 0, 0));
        assertNotEquals(zero, new Vector4f(0, 1, 0, 0));
        assertNotEquals(zero, new Vector4f(0, 0, 1, 0));
        assertNotEquals(zero, new Vector4f(0, 0, 0, 1));
        assertNotEquals(zero, new Vector4f(-0.0f, 0, 0, 0));
        assertEquals(new Vector4f(Float.NaN, 0, 0, 0), new Vector4f(Float.intBitsToFloat(0x7fc00001), 0, 0, 0));
    }

    @Test
    void comparesEachCoordinateWithinAnExplicitTolerance() {
        double tolerance = 1e-7f;
        Vector4f near = new Vector4f(0, 0, 0, 1e-8f);
        assertNotEquals(zero, near);
        assertTrue(zero.approximatelyEquals(near, tolerance));
        assertTrue(near.approximatelyEquals(zero, tolerance));
        assertFalse(near.approximatelyEquals(zero, tolerance / 100));
        assertTrue(zero.approximatelyEquals(new Vector4f(-0.0f, 0, 0, 0), tolerance));
        assertFalse(zero.approximatelyEquals(new Vector4f(1e-7f, 0, 0, 0), tolerance));
        assertFalse(zero.approximatelyEquals(new Vector4f(0, 1e-7f, 0, 0), tolerance));
        assertFalse(zero.approximatelyEquals(new Vector4f(0, 0, 1e-7f, 0), tolerance));
        assertFalse(zero.approximatelyEquals(new Vector4f(0, 0, 0, 1e-7f), tolerance));
        assertFalse(zero.approximatelyEquals(null, tolerance));
        for (float value : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            Vector4f nonFinite = new Vector4f(value, 0, 0, 0);
            assertEquals(nonFinite, new Vector4f(value, 0, 0, 0));
            assertFalse(nonFinite.approximatelyEquals(nonFinite, tolerance));
        }

        for (double invalid : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> zero.approximatelyEquals(near, invalid));
        }
    }
}
