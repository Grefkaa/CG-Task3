package com.cgvsu.objreader;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class ObjReaderTest {

    @Test
    void readsTriangleForVectorCalculationsWithoutOptionalAttributes() {
        Model model = ObjReader.read("""
                v 0 0 0
                v 2 0 0
                v 0 3 0
                f 1 2 3
                """);
        Polygon face = model.polygons.get(0);
        Assertions.assertEquals(List.of(0, 1, 2), face.getVertexIndices());
        Assertions.assertTrue(face.getTextureVertexIndices().isEmpty());
        Assertions.assertTrue(face.getNormalIndices().isEmpty());
        Vector3f a = model.vertices.get(face.getVertexIndices().get(0));
        Vector3f b = model.vertices.get(face.getVertexIndices().get(1));
        Vector3f c = model.vertices.get(face.getVertexIndices().get(2));
        Vector3f normal = b.subtract(a).cross(c.subtract(a));
        Assertions.assertEquals(0f, normal.x);
        Assertions.assertEquals(0f, normal.y);
        Assertions.assertEquals(6f, normal.z);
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
        Assertions.assertEquals(3, model.vertices.size());
        Assertions.assertEquals(-1.5f, model.vertices.get(0).x);
        Assertions.assertEquals(0.25f, model.textureVertices.get(0).x);
        Assertions.assertEquals(0.75f, model.textureVertices.get(0).y);
        Assertions.assertEquals(-1f, model.normals.get(0).z);
        Polygon face = model.polygons.get(0);
        Assertions.assertEquals(List.of(2, 1, 0), face.getVertexIndices());
        Assertions.assertEquals(List.of(0, 0, 0), face.getTextureVertexIndices());
        Assertions.assertEquals(List.of(0, 0, 0), face.getNormalIndices());
    }

    @Test
    void reportsPhysicalLineAfterBlankLineAndComment() {
        ObjReaderException error = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.read("   \n# comment\nv 1 2"));
        Assertions.assertEquals("Error parsing OBJ file on line: 3. Too few vertex arguments.", error.getMessage());
    }

    @Test
    public void testParseVertex01() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03"));
        final Vector3f result = ObjReader.parseVertex(wordsInLineWithoutToken, 5);
        final Vector3f expectedResult = new Vector3f(1.01f, 1.02f, 1.03f);
        Assertions.assertTrue(result.equals(expectedResult));
    }

    @Test
    public void testParseVertex02() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("ab", "o", "ba"));
        try {
            ObjReader.parseVertex(wordsInLineWithoutToken, 10);
            Assertions.fail();

        } catch (ObjReaderException exception) {
            String expectedError = "Error parsing OBJ file on line: 10. Failed to parse float value.";
            Assertions.assertEquals(expectedError, exception.getMessage());
        }
    }

    @Test
    public void testParseVertex03() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.0", "2.0"));
        try {
            ObjReader.parseVertex(wordsInLineWithoutToken, 10);
            Assertions.fail();

        } catch (ObjReaderException exception) {
            String expectedError = "Error parsing OBJ file on line: 10. Too few vertex arguments.";
            Assertions.assertEquals(expectedError, exception.getMessage());
        }
    }

    @Test
    public void testParseVertex04() {
        ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.0", "2.0", "3.0", "4.0"));
        ObjReaderException error = Assertions.assertThrows(ObjReaderException.class,
                () -> ObjReader.parseVertex(wordsInLineWithoutToken, 10));
        Assertions.assertEquals("Error parsing OBJ file on line: 10. Too many vertex arguments.", error.getMessage());
    }
}
