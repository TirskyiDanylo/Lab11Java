package com.lab11.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// окремий клас для з'єднання з БД, параметри беруться з файлу db.properties
public class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private String url;
    private String user;
    private String password;

    public DBConnection() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new IOException("Не знайдено файл " + PROPERTIES_FILE);
            }
            props.load(in);
        }
        url = props.getProperty("db.url");
        user = props.getProperty("db.user");
        password = props.getProperty("db.password");
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }
}
