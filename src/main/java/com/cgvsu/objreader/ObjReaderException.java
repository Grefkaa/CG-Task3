package com.cgvsu.objreader;

public class ObjReaderException extends RuntimeException {
    private final int lineNumber;

    public ObjReaderException(String errorMessage, int lineNumber) {
        super("Error parsing OBJ file on line: " + lineNumber + ". " + errorMessage);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
