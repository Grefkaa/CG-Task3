package com.cgvsu.objreader;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObjReaderTest {

    @Test
    void readsTriangleForVectorCalculationsWithoutOptionalAttributes() {
        Model model = ObjReader.read("""
                v 0 0 0
                v 2 0 0
                v 0 3 0
                f 1 2 3
                """);
        Polygon face = model.getPolygons().get(0);
        assertEquals(List.of(0, 1, 2), face.getVertexIndices());
        assertTrue(face.getTextureVertexIndices().isEmpty());
        assertTrue(face.getNormalIndices().isEmpty());
        Vector3f a = model.getVertices().get(face.getVertexIndices().get(0));
        Vector3f b = model.getVertices().get(face.getVertexIndices().get(1));
        Vector3f c = model.getVertices().get(face.getVertexIndices().get(2));
        Vector3f normal = b.subtract(a).cross(c.subtract(a));
        assertEquals(0f, normal.x);
        assertEquals(0f, normal.y);
        assertEquals(6f, normal.z);
    }

    @Test
    void readsIndentedGeometryWithTextureAndNormalIndices() {
        Model model = ObjReader.read("""
                  v -1.5 0 0
                v 0 1 0 # second vertex
                v 1 0 0
                vt 0.25 0.75
                vn 0 0 -1
                f 3/1/1 2/1/1 1/1/1
                """);
        assertEquals(3, model.getVertices().size());
        assertEquals(-1.5f, model.getVertices().get(0).x);
        assertEquals(0.25f, model.getTextureVertices().get(0).x);
        assertEquals(0.75f, model.getTextureVertices().get(0).y);
        assertEquals(-1f, model.getNormals().get(0).z);
        Polygon face = model.getPolygons().get(0);
        assertEquals(List.of(2, 1, 0), face.getVertexIndices());
        assertEquals(List.of(0, 0, 0), face.getTextureVertexIndices());
        assertEquals(List.of(0, 0, 0), face.getNormalIndices());
    }

    @Test
    void reportsPhysicalLineAfterBlankLineAndComment() {
        ObjReaderException error = assertThrows(ObjReaderException.class,
                () -> ObjReader.read("   \n# comment\nv 1 2"));
        assertEquals("Error parsing OBJ file on line: 3. Too few vertex arguments.", error.getMessage());
    }

    @Test
    void readsVertexCoordinatesInOrder() {
        assertEquals(new Vector3f(1.01f, 1.02f, 1.03f),
                ObjReader.read("v 1.01 1.02 1.03").getVertices().get(0));
    }

    @Test
    void reportsInvalidFloat() {
        ObjReaderException error = assertThrows(ObjReaderException.class,
                () -> ObjReader.read("v ab o ba"));
        assertEquals("Error parsing OBJ file on line: 1. Failed to parse float value.", error.getMessage());
    }

    @Test
    void rejectsNonFiniteAndOverflowingCoordinates() {
        for (String line : List.of("v 1e100 0 0", "vt 0 NaN", "vn 0 0 -Infinity")) {
            ObjReaderException error = assertThrows(ObjReaderException.class,
                    () -> ObjReader.read("# origin\n" + line), line);
            assertEquals(2, error.getLineNumber());
        }
    }

    @Test
    void rejectsIncompleteVertex() {
        ObjReaderException error = assertThrows(ObjReaderException.class,
                () -> ObjReader.read("v 1.0 2.0"));
        assertEquals("Error parsing OBJ file on line: 1. Too few vertex arguments.", error.getMessage());
    }

    @Test
    void rejectsFourthVertexCoordinate() {
        ObjReaderException error = assertThrows(ObjReaderException.class,
                () -> ObjReader.read("v 1 2 3 4"));
        assertEquals("Error parsing OBJ file on line: 1. Too many vertex arguments.", error.getMessage());
    }

    @Test
    void readsForwardReferencesFromCallerOwnedReader() throws IOException {
        StringReader source = new StringReader("""
                f 1//1 2//1 3//1
                v 0 0 0
                v 2 0 0
                v 0 1 0
                vn 0 0 1
                """);
        Model model = ObjReader.read(source);
        Polygon polygon = model.getPolygons().get(0);
        assertEquals(List.of(0, 1, 2), polygon.getVertexIndices());
        assertTrue(polygon.getTextureVertexIndices().isEmpty());
        assertEquals(List.of(0, 0, 0), polygon.getNormalIndices());
        assertEquals(-1, source.read());
    }

    @Test
    void preservesInputFailureForTheCaller() {
        IOException failure = new IOException("Input disconnected");
        BufferedReader source = new BufferedReader(new StringReader("")) {
            @Override
            public String readLine() throws IOException {
                throw failure;
            }
        };
        assertSame(failure, assertThrows(IOException.class, () -> ObjReader.read(source)));
    }

    @Test
    void reportsMalformedFacesAtOriginalLine() {
        for (String face : List.of("1 2", "1/ 2/ 3/", "1/1 2 3", "1 0 3", "-1 2 3", "1 2 4",
                "1/1 2/1 3/1", "1//1 2//1 3//1")) {
            String obj = "# header\nf " + face + "\nv 0 0 0\nv 1 0 0\nv 0 1 0";
            ObjReaderException error = assertThrows(ObjReaderException.class, () -> ObjReader.read(obj), face);
            assertEquals(2, error.getLineNumber(), error.getMessage());
        }
    }
}
