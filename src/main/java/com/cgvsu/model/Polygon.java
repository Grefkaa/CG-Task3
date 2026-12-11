package com.cgvsu.model;

import java.util.List;

public final class Polygon {
    private final List<Integer> vertexIndices;
    private final List<Integer> textureVertexIndices;
    private final List<Integer> normalIndices;

    public Polygon(List<Integer> vertexIndices, List<Integer> textureVertexIndices, List<Integer> normalIndices) {
        this.vertexIndices = copyIndices(vertexIndices);
        this.textureVertexIndices = copyIndices(textureVertexIndices);
        this.normalIndices = copyIndices(normalIndices);
        int size = this.vertexIndices.size();
        if (size < 3) {
            throw new IllegalArgumentException("A face needs at least three vertices.");
        }
        checkAttributeSize(this.textureVertexIndices, size);
        checkAttributeSize(this.normalIndices, size);
    }

    private static List<Integer> copyIndices(List<Integer> source) {
        List<Integer> indices = List.copyOf(source);
        for (int index : indices) {
            if (index < 0) {
                throw new IllegalArgumentException("Model indices must be non-negative.");
            }
        }
        return indices;
    }

    private static void checkAttributeSize(List<Integer> indices, int size) {
        if (!indices.isEmpty() && indices.size() != size) {
            throw new IllegalArgumentException("Face attributes must be specified for every vertex or none.");
        }
    }

    public List<Integer> getVertexIndices() {
        return vertexIndices;
    }

    public List<Integer> getTextureVertexIndices() {
        return textureVertexIndices;
    }

    public List<Integer> getNormalIndices() {
        return normalIndices;
    }
}
