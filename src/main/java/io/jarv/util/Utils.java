package io.jarv.util;

public class Utils {

    private Utils() {
        throw new IllegalStateException("Utility class");
    }

    public static boolean isNullOrEmpty(String s) {
        return s == null || s.isBlank();
    }

    public static boolean isPresent(String s) {
        return !isNullOrEmpty(s);
    }
}
