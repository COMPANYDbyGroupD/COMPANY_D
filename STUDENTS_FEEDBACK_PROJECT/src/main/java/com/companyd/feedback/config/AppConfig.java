package com.companyd.feedback.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads config.properties (brief: settings are not hard-coded).
 * Order: the file inside the program, then a config.properties file in the folder you run from,
 * then environment variables such as DB_PASSWORD (best for passwords).
 * Branch: feature/d1-architecture (Amarasinghe)
 */
public class AppConfig {

    private final Properties props = new Properties();

    public AppConfig() {
        try (InputStream in = AppConfig.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
        File local = new File("config.properties");
        if (local.exists()) {
            try (InputStream in = new FileInputStream(local)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Could not read " + local.getAbsolutePath(), e);
            }
        }
    }

    /**
     * A setting. The environment variable wins if it exists: "db.password" is read from DB_PASSWORD.
     * A Java option such as -Ddb.url=... or -DDB_URL=... also wins.
     */
    public String get(String key, String defaultValue) {
        String envName = key.toUpperCase().replace('.', '_').replace('-', '_');
        String value = System.getenv(envName);
        if (value == null) {
            value = System.getProperty(key);
        }
        if (value == null) {
            value = System.getProperty(envName); // NetBeans VM option such as -DDB_URL=...
        }
        if (value == null) {
            value = props.getProperty(key);
        }
        return value == null ? defaultValue : value.trim();
    }

    public int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }
}
