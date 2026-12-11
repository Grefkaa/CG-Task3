package com.cgvsu.math;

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

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Vector3f other
                && Float.compare(x, other.x) == 0
                && Float.compare(y, other.y) == 0
                && Float.compare(z, other.z) == 0;
    }

    @Override
    public int hashCode() {
        int hash = Float.hashCode(x);
        hash = 31 * hash + Float.hashCode(y);
        return 31 * hash + Float.hashCode(z);
    }

    public boolean approximatelyEquals(Vector3f other, double tolerance) {
        if (!Double.isFinite(tolerance) || tolerance <= 0) {
            throw new IllegalArgumentException("Tolerance must be finite and positive");
        }
        return other != null
                && Math.abs((double) x - other.x) < tolerance
                && Math.abs((double) y - other.y) < tolerance
                && Math.abs((double) z - other.z) < tolerance;
    }
}
