package com.cgvsu.model;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Model {
    private final List<Vector3f> vertices = new ArrayList<>();
    private final List<Vector2f> textureVertices = new ArrayList<>();
    private final List<Vector3f> normals = new ArrayList<>();
    private final List<Polygon> polygons = new ArrayList<>();

    public List<Vector3f> getVertices() {
        return Collections.unmodifiableList(vertices);
    }

    public List<Vector2f> getTextureVertices() {
        return Collections.unmodifiableList(textureVertices);
    }

    public List<Vector3f> getNormals() {
        return Collections.unmodifiableList(normals);
    }

    public List<Polygon> getPolygons() {
        return Collections.unmodifiableList(polygons);
    }

    public void addVertex(Vector3f vertex) {
        vertices.add(Objects.requireNonNull(vertex));
    }

    public void setVertex(int index, Vector3f vertex) {
        vertices.set(index, Objects.requireNonNull(vertex));
    }

    public void addTextureVertex(Vector2f textureVertex) {
        textureVertices.add(Objects.requireNonNull(textureVertex));
    }

    public void setTextureVertex(int index, Vector2f textureVertex) {
        textureVertices.set(index, Objects.requireNonNull(textureVertex));
    }

    public void addNormal(Vector3f normal) {
        normals.add(Objects.requireNonNull(normal));
    }

    public void setNormal(int index, Vector3f normal) {
        normals.set(index, Objects.requireNonNull(normal));
    }

    public void addPolygon(Polygon polygon) {
        checkReferences(polygon);
        polygons.add(polygon);
    }

    public void setPolygon(int index, Polygon polygon) {
        checkReferences(polygon);
        polygons.set(index, polygon);
    }

    public void removePolygon(int index) {
        polygons.remove(index);
    }

    private void checkReferences(Polygon polygon) {
        checkIndices(polygon.getVertexIndices(), vertices.size(), "vertex");
        checkIndices(polygon.getTextureVertexIndices(), textureVertices.size(), "texture vertex");
        checkIndices(polygon.getNormalIndices(), normals.size(), "normal");
    }

    private static void checkIndices(List<Integer> indices, int size, String attribute) {
        for (int index : indices) {
            if (index >= size) {
                throw new IllegalArgumentException("Unknown " + attribute + " index: " + index + " (zero-based).");
            }
        }
    }
}
