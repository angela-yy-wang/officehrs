package finalproject;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single place for database connection settings.
 *
 * Settings are read from db.properties on the classpath (copy
 * src/main/java/db.properties.example to src/main/java/db.properties and fill
 * it in). The environment variables DB_URL, DB_USER and DB_PASSWORD override
 * the file when set.
 */
public final class Database {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/finalproject";

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver not found: " + e.getMessage());
        }

        Properties props = new Properties();
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Could not read db.properties: " + e.getMessage());
        }

        url = setting("DB_URL", props.getProperty("db.url"), DEFAULT_URL);
        user = setting("DB_USER", props.getProperty("db.user"), null);
        password = setting("DB_PASSWORD", props.getProperty("db.password"), null);
    }

    private Database() {}

    private static String setting(String envName, String fileValue, String fallback) {
        String env = System.getenv(envName);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        if (fileValue != null && !fileValue.isEmpty()) {
            return fileValue;
        }
        return fallback;
    }

    public static Connection getConnection() throws SQLException {
        if (user == null || password == null) {
            throw new SQLException("Database credentials are not configured. Copy "
                    + "src/main/java/db.properties.example to db.properties and fill it in, "
                    + "or set the DB_USER and DB_PASSWORD environment variables.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
