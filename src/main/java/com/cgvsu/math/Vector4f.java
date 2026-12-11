package com.cgvsu.math;

public final class Vector4f {
    public final float x;
    public final float y;
    public final float z;
    public final float w;

    public Vector4f(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Vector4f add(Vector4f other) {
        return new Vector4f(x + other.x, y + other.y, z + other.z, w + other.w);
    }

    public Vector4f subtract(Vector4f other) {
        return new Vector4f(x - other.x, y - other.y, z - other.z, w - other.w);
    }

    public Vector4f multiply(float scalar) {
        return new Vector4f(x * scalar, y * scalar, z * scalar, w * scalar);
    }

    public Vector4f divide(float scalar) {
        if (scalar == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector4f(x / scalar, y / scalar, z / scalar, w / scalar);
    }

    public double dot(Vector4f other) {
        return (double) x * other.x + (double) y * other.y + (double) z * other.z + (double) w * other.w;
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    public Vector4f normalize() {
        double norm = length();
        if (norm == 0 || !Double.isFinite(norm)) {
            throw new ArithmeticException("Cannot normalize a vector of zero or non-finite length");
        }
        return new Vector4f((float) (x / norm), (float) (y / norm), (float) (z / norm), (float) (w / norm));
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ", " + w + ")";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Vector4f other
                && Float.compare(x, other.x) == 0
                && Float.compare(y, other.y) == 0
                && Float.compare(z, other.z) == 0
                && Float.compare(w, other.w) == 0;
    }

    @Override
    public int hashCode() {
        int hash = Float.hashCode(x);
        hash = 31 * hash + Float.hashCode(y);
        hash = 31 * hash + Float.hashCode(z);
        return 31 * hash + Float.hashCode(w);
    }

    public boolean approximatelyEquals(Vector4f other, double tolerance) {
        if (!Double.isFinite(tolerance) || tolerance <= 0) {
            throw new IllegalArgumentException("Tolerance must be finite and positive");
        }
        return other != null
                && Math.abs((double) x - other.x) < tolerance
                && Math.abs((double) y - other.y) < tolerance
                && Math.abs((double) z - other.z) < tolerance
                && Math.abs((double) w - other.w) < tolerance;
    }
}
