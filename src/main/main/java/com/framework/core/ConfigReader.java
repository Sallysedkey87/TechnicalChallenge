package com.framework.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties properties = new Properties();

    static {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new RuntimeException(CONFIG_FILE + " not found on classpath (expected under src/test/resources)");
            }
            properties.load(is);
            log.info("Loaded configuration from classpath:{}", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Unable to load " + CONFIG_FILE, e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null) {
            throw new RuntimeException("Missing required config key: " + key);
        }
        return value;
    }

    public static String get(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String browser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static boolean headless() {
        return getBoolean("headless");
    }

    public static String baseUrl() {
        return get("baseUrl");
    }

    public static int implicitWait() {
        return getInt("implicitWait");
    }

    public static int explicitWait() {
        return getInt("explicitWait");
    }

    public static int pageLoadTimeout() {
        return getInt("pageLoadTimeout");
    }

    public static boolean selfHealingEnabled() {
        return Boolean.parseBoolean(get("selfHealing.enabled", "false"));
    }
}
