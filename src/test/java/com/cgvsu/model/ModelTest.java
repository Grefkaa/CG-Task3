package com.cgvsu.model;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    @Test
    void polygonKeepsItsOwnReadOnlyIndices() {
        List<Integer> source = new ArrayList<>(List.of(0, 1, 2, 3));
        Polygon polygon = new Polygon(source, List.of(), source);
        source.clear();
        assertEquals(List.of(0, 1, 2, 3), polygon.getVertexIndices());
        assertEquals(List.of(0, 1, 2, 3), polygon.getNormalIndices());
        assertThrows(UnsupportedOperationException.class, () -> polygon.getVertexIndices().clear());
    }

    @Test
    void polygonRejectsMissingCornersAndInvalidAttributes() {
        List<Integer> triangle = List.of(0, 1, 2);
        assertThrows(IllegalArgumentException.class, () -> new Polygon(List.of(0, 1), List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Polygon(triangle, List.of(0), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Polygon(triangle, List.of(), List.of(-1, 0, 1)));
    }

    private static Model triangle() {
        Model model = new Model();
        model.addVertex(new Vector3f(0, 0, 0));
        model.addVertex(new Vector3f(1, 0, 0));
        model.addVertex(new Vector3f(0, 1, 0));
        model.addTextureVertex(new Vector2f(0, 0));
        model.addNormal(new Vector3f(0, 0, 1));

        List<Integer> shared = List.of(0, 0, 0);
        model.addPolygon(new Polygon(List.of(0, 1, 2), shared, shared));
        return model;
    }

    @Test
    void modelViewsAreReadOnlyAndReflectEdits() {
        Model model = triangle();
        List<Vector3f> vertices = model.getVertices();
        Polygon face = model.getPolygons().get(0);
        assertThrows(UnsupportedOperationException.class, vertices::clear);
        assertThrows(UnsupportedOperationException.class, () -> model.getPolygons().clear());
        assertThrows(NullPointerException.class, () -> model.setVertex(0, null));

        Vector3f vertex = new Vector3f(-1, -1, 0);
        model.setVertex(0, vertex);
        assertSame(vertex, vertices.get(face.getVertexIndices().get(0)));
        model.setTextureVertex(0, new Vector2f(0.5f, 1));
        model.setNormal(0, new Vector3f(0, 0, -1));
        assertEquals(0.5f, model.getTextureVertices().get(0).x);
        assertEquals(-1f, model.getNormals().get(0).z);
    }

    @Test
    void invalidReferencesLeaveExistingFacesIntact() {
        Model model = triangle();
        Polygon face = model.getPolygons().get(0);
        Polygon invalid = new Polygon(face.getVertexIndices(), List.of(1, 1, 1), face.getNormalIndices());
        assertThrows(IllegalArgumentException.class, () -> model.setPolygon(0, invalid));
        assertThrows(IllegalArgumentException.class, () -> model.addPolygon(invalid));
        assertEquals(List.of(face), model.getPolygons());
    }

    @Test
    void modelCanReplaceAndRemoveFaces() {
        Model model = triangle();
        List<Integer> shared = List.of(0, 0, 0);
        Polygon reversed = new Polygon(List.of(2, 1, 0), shared, shared);
        model.setPolygon(0, reversed);
        assertSame(reversed, model.getPolygons().get(0));
        model.removePolygon(0);
        assertTrue(model.getPolygons().isEmpty());
    }
}
