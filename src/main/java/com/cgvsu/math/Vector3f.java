package com.cgvsu.math;

/** Неизменяемый вектор-столбец. */
public final class Vector3f {
    public final float x;
    public final float y;
    public final float z;

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f add(Vector3f other) {
        return new Vector3f(x + other.x, y + other.y, z + other.z);
    }

    public Vector3f subtract(Vector3f other) {
        return new Vector3f(x - other.x, y - other.y, z - other.z);
    }

    public Vector3f multiply(float scalar) {
        return new Vector3f(x * scalar, y * scalar, z * scalar);
    }

    public Vector3f divide(float scalar) {
        if (scalar == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector3f(x / scalar, y / scalar, z / scalar);
    }

    public double dot(Vector3f other) {
        return (double) x * other.x + (double) y * other.y + (double) z * other.z;
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    public Vector3f normalize() {
        double norm = length();
        if (norm == 0 || !Double.isFinite(norm)) {
            throw new ArithmeticException("Cannot normalize a vector of zero or non-finite length");
        }
        return new Vector3f((float) (x / norm), (float) (y / norm), (float) (z / norm));
    }

    public Vector3f cross(Vector3f other) {
        return new Vector3f(
                (float) ((double) y * other.z - (double) z * other.y),
                (float) ((double) z * other.x - (double) x * other.z),
                (float) ((double) x * other.y - (double) y * other.x));
    }

    /** Сравнение координат с допуском из исходного ObjReader. */
    public boolean equals(Vector3f other) {
        final float epsilon = 1e-7f;
        return other != null && Math.abs(x - other.x) < epsilon
                && Math.abs(y - other.y) < epsilon && Math.abs(z - other.z) < epsilon;
    }
}
