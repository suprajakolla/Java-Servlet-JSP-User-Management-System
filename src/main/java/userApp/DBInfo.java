
package userApp;

public final class DBInfo {

    private DBInfo() {
    }

    public static String getDriver() {
        return getRequired("DB_DRIVER");
    }

    public static String getDbUrl() {
        return getRequired("DB_URL");
    }

    public static String getUsername() {
        return getRequired("DB_USERNAME");
    }

    public static String getPassword() {
        return getRequired("DB_PASSWORD");
    }

    private static String getRequired(String name) {

        String value = System.getenv(name);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Missing environment variable: " + name
            );
        }

        return value.trim();
    }
}
