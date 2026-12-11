package com.cgvsu.math;

public final class Vector2f {
    public final float x;
    public final float y;

    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vector2f add(Vector2f other) {
        return new Vector2f(x + other.x, y + other.y);
    }

    public Vector2f subtract(Vector2f other) {
        return new Vector2f(x - other.x, y - other.y);
    }

    public Vector2f multiply(float scalar) {
        return new Vector2f(x * scalar, y * scalar);
    }

    public Vector2f divide(float scalar) {
        if (scalar == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector2f(x / scalar, y / scalar);
    }

    public double dot(Vector2f other) {
        return (double) x * other.x + (double) y * other.y;
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    public Vector2f normalize() {
        double norm = length();
        if (norm == 0 || !Double.isFinite(norm)) {
            throw new ArithmeticException("Cannot normalize a vector of zero or non-finite length");
        }
        return new Vector2f((float) (x / norm), (float) (y / norm));
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Vector2f other
                && Float.compare(x, other.x) == 0
                && Float.compare(y, other.y) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * Float.hashCode(x) + Float.hashCode(y);
    }

    public boolean approximatelyEquals(Vector2f other, double tolerance) {
        if (!Double.isFinite(tolerance) || tolerance <= 0) {
            throw new IllegalArgumentException("Tolerance must be finite and positive");
        }
        return other != null
                && Math.abs((double) x - other.x) < tolerance
                && Math.abs((double) y - other.y) < tolerance;
    }
}
