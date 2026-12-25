package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ObjReader {
    private record ParsedFace(Polygon polygon, int lineNumber) {}

    private ObjReader() {}

    public static Model read(String fileContent) {
        try {
            return read(new StringReader(fileContent));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Model read(Reader source) throws IOException {
        BufferedReader reader = source instanceof BufferedReader buffered ? buffered : new BufferedReader(source);
        Model model = new Model();
        List<ParsedFace> faces = new ArrayList<>();
        int lineNumber = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            int comment = line.indexOf('#');
            if (comment >= 0) {
                line = line.substring(0, comment);
            }
            line = line.strip();
            if (line.isEmpty()) {
                continue;
            }

            List<String> words = Arrays.asList(line.split("\\s+"));
            List<String> args = words.subList(1, words.size());
            switch (words.get(0)) {
                case "v" -> model.addVertex(parseVertex(args, lineNumber));
                case "vt" -> model.addTextureVertex(parseTextureVertex(args, lineNumber));
                case "vn" -> model.addNormal(parseVector3(args, "normal", lineNumber));
                case "f" -> faces.add(new ParsedFace(parseFace(args, lineNumber), lineNumber));
                default -> { }
            }
        }

        for (ParsedFace face : faces) {
            try {
                model.addPolygon(face.polygon());
            } catch (IllegalArgumentException e) {
                throw new ObjReaderException(e.getMessage(), face.lineNumber());
            }
        }
        return model;
    }

    private static Vector3f parseVertex(List<String> args, int lineNumber) {
        if (args.size() > 3) {
            throw new ObjReaderException("Too many vertex arguments.", lineNumber);
        }
        return parseVector3(args, "vertex", lineNumber);
    }

    private static Vector2f parseTextureVertex(List<String> args, int lineNumber) {
        requireComponents(args, 2, "texture vertex", lineNumber);
        return new Vector2f(component(args, 0, lineNumber), component(args, 1, lineNumber));
    }

    private static Vector3f parseVector3(List<String> args, String kind, int lineNumber) {
        requireComponents(args, 3, kind, lineNumber);
        return new Vector3f(component(args, 0, lineNumber), component(args, 1, lineNumber),
                component(args, 2, lineNumber));
    }

    private static void requireComponents(List<String> args, int count, String kind, int lineNumber) {
        if (args.size() < count) {
            throw new ObjReaderException("Too few " + kind + " arguments.", lineNumber);
        }
    }

    private static float component(List<String> args, int index, int lineNumber) {
        try {
            float value = Float.parseFloat(args.get(index));
            if (!Float.isFinite(value)) {
                throw new ObjReaderException("Expected a finite coordinate.", lineNumber);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse float value.", lineNumber);
        }
    }

    private static Polygon parseFace(List<String> args, int lineNumber) {
        List<Integer> vertices = new ArrayList<>();
        List<Integer> textureVertices = new ArrayList<>();
        List<Integer> normals = new ArrayList<>();
        for (String corner : args) {
            String[] parts = corner.split("/", -1);
            if (parts.length > 3 || parts[parts.length - 1].isEmpty()) {
                throw new ObjReaderException("Invalid face corner: " + corner, lineNumber);
            }
            vertices.add(parseIndex(parts[0], lineNumber));
            if (parts.length >= 2 && !parts[1].isEmpty()) {
                textureVertices.add(parseIndex(parts[1], lineNumber));
            }
            if (parts.length == 3) {
                normals.add(parseIndex(parts[2], lineNumber));
            }
        }
        try {
            return new Polygon(vertices, textureVertices, normals);
        } catch (IllegalArgumentException e) {
            throw new ObjReaderException(e.getMessage(), lineNumber);
        }
    }

    private static int parseIndex(String word, int lineNumber) {
        int index;
        try {
            index = Integer.parseInt(word);
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse int value.", lineNumber);
        }
        if (index <= 0) {
            throw new ObjReaderException("Expected a positive OBJ index.", lineNumber);
        }
        return index - 1;
    }
}
