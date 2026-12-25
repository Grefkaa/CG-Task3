package com.cgvsu.math;

public interface LinearSystem<V> {
    V solve(V rhs);

    V multiply(V vector);
}
