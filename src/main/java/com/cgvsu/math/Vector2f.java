package com.cgvsu.math;

/** Неизменяемый вектор-столбец. */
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
}
