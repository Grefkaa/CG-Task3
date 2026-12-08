package com.cgvsu;

import com.cgvsu.math.Matrix3f;
import com.cgvsu.math.Vector3f;

import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        Vector3f u = new Vector3f(3, 4, 0);
        Vector3f v = new Vector3f(1, 2, 0);
        System.out.println("Векторы   u = " + format(u) + "   v = " + format(v));
        System.out.println("u + v = " + format(u.add(v)) + "   u - v = " + format(u.subtract(v)));
        System.out.println("2u = " + format(u.multiply(2)) + "   u / 2 = " + format(u.divide(2)));
        System.out.println("Длина u = " + u.length() + "   Единичное направление u = " + format(u.normalize()));
        System.out.println("Скалярное произведение dot(u, v) = " + u.dot(v));
        System.out.println("Векторное произведение cross(u, v) = " + format(u.cross(v)));

        Matrix3f a = new Matrix3f(new float[][]{
                {0, 2, 0},
                {1, 0, 0},
                {0, 1, 1}
        });
        Matrix3f identity = Matrix3f.identity();
        Matrix3f inverse = a.inverse();
        System.out.println();
        System.out.println("Матрица A = " + format(a) + "   (по строкам)");
        System.out.println("A + I = " + format(a.add(identity)));
        System.out.println("A - I = " + format(a.subtract(identity)));
        System.out.println("Транспонированная A = " + format(a.transpose()));
        System.out.println("Образ вектора-столбца A * u = " + format(a.multiply(u)));
        System.out.println("Определитель A = " + a.determinant());
        System.out.println("Обратная A^(-1) = " + format(inverse));
        System.out.println("A * A^(-1) = " + format(a.multiply(inverse)));

        Vector3f rhs = new Vector3f(4, 3, 1);
        Vector3f x = a.solve(rhs);
        System.out.println();
        System.out.println("Система A * x = b, где b = " + format(rhs));
        System.out.println("Метод Гаусса даёт x = " + format(x) + "   Проверка A * x = " + format(a.multiply(x)));
    }

    private static String format(Vector3f v) {
        return "(" + v.x + ", " + v.y + ", " + v.z + ")";
    }

    private static String format(Matrix3f m) {
        float[][] rows = new float[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                rows[i][j] = m.get(i, j);
            }
        }
        return Arrays.deepToString(rows);
    }
}
