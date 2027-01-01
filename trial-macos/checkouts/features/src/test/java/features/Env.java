package features;

/** Where things are. The defaults point to QA. */
final class Env {

    static String get(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isEmpty() ? fallback : value;
    }
}
