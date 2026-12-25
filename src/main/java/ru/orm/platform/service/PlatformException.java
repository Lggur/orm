package ru.orm.platform.service;

public class PlatformException extends RuntimeException {
    public enum Kind { NOT_FOUND, INVALID, CONFLICT }

    private final Kind kind;

    private PlatformException(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    public static PlatformException missing(String message) {
        return new PlatformException(Kind.NOT_FOUND, message);
    }

    public static PlatformException invalid(String message) {
        return new PlatformException(Kind.INVALID, message);
    }

    public static PlatformException conflict(String message) {
        return new PlatformException(Kind.CONFLICT, message);
    }
}
