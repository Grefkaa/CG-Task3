package com.cgvsu;

import com.cgvsu.math.LinearSystem;
import com.cgvsu.math.Matrix3f;
import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;

public class Main {

    public static void main(String[] args) {
        Vector3f u = new Vector3f(3, 4, 0);
        Vector3f v = new Vector3f(1, 2, 0);
        showVectors(u, v);

        Matrix3f a = new Matrix3f(new float[][]{
                {0, 2, 0},
                {1, 0, 0},
                {0, 1, 1}
        });
        showMatrixOperations(a, u);
        showSolution(a, new Vector3f(4, 3, 1));

        Matrix4f translation = new Matrix4f(new float[][]{
                {1, 0, 0, 3},
                {0, 1, 0, 1},
                {0, 0, 1, -2},
                {0, 0, 0, 1}
        });
        System.out.println();
        System.out.println("Ищем исходную точку до переноса на (3, 1, -2). Для точки w = 1.");
        System.out.println("Матрица переноса A = " + translation);
        showSolution(translation, new Vector4f(4, 3, 1, 1));
    }

    private static void showVectors(Vector3f u, Vector3f v) {
        System.out.println("Векторы   u = " + u + "   v = " + v);
        System.out.println("u + v = " + u.add(v) + "   u - v = " + u.subtract(v));
        System.out.println("2u = " + u.multiply(2) + "   u / 2 = " + u.divide(2));
        System.out.println("Длина u = " + u.length() + "   Единичное направление u = " + u.normalize());
        System.out.println("Скалярное произведение dot(u, v) = " + u.dot(v));
        System.out.println("Векторное произведение cross(u, v) = " + u.cross(v));
    }

    private static void showMatrixOperations(Matrix3f a, Vector3f u) {
        Matrix3f identity = Matrix3f.identity();
        Matrix3f inverse = a.inverse();
        System.out.println();
        System.out.println("Матрица A = " + a + "   (по строкам)");
        System.out.println("A + I = " + a.add(identity));
        System.out.println("A - I = " + a.subtract(identity));
        System.out.println("Транспонированная A = " + a.transpose());
        System.out.println("Образ вектора-столбца A * u = " + a.multiply(u));
        System.out.println("Определитель A = " + a.determinant());
        System.out.println("Обратная A^(-1) = " + inverse);
        System.out.println("A * A^(-1) = " + a.multiply(inverse));
        System.out.println();
    }

    private static <V> void showSolution(LinearSystem<V> system, V rhs) {
        V x = system.solve(rhs);
        System.out.println("Система A * x = b, где b = " + rhs);
        System.out.println("Метод Гаусса даёт x = " + x + "   Проверка A * x = " + system.multiply(x));
    }
}
