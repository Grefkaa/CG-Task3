package com.cgvsu;

import com.cgvsu.math.Matrix3f;
import com.cgvsu.math.Vector3f;

public class Main {

    public static void main(String[] args) {
        Vector3f u = new Vector3f(3, 4, 0);
        Vector3f v = new Vector3f(1, 2, 0);
        System.out.println("Векторы   u = " + u + "   v = " + v);
        System.out.println("u + v = " + u.add(v) + "   u - v = " + u.subtract(v));
        System.out.println("2u = " + u.multiply(2) + "   u / 2 = " + u.divide(2));
        System.out.println("Длина u = " + u.length() + "   Единичное направление u = " + u.normalize());
        System.out.println("Скалярное произведение dot(u, v) = " + u.dot(v));
        System.out.println("Векторное произведение cross(u, v) = " + u.cross(v));

        Matrix3f a = new Matrix3f(new float[][]{
                {0, 2, 0},
                {1, 0, 0},
                {0, 1, 1}
        });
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

        Vector3f rhs = new Vector3f(4, 3, 1);
        Vector3f x = a.solve(rhs);
        System.out.println();
        System.out.println("Система A * x = b, где b = " + rhs);
        System.out.println("Метод Гаусса даёт x = " + x + "   Проверка A * x = " + a.multiply(x));
    }
}
