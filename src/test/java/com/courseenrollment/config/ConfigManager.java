package com.courseenrollment.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {

    private static final Properties props = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) throw new RuntimeException("config.properties not found");
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config", e);
        }
    }

    public static String get(String key) {
        // env vars take priority, then system props, then file
        String env = System.getenv(key.replace(".", "_").toUpperCase());
        if (env != null) return env;

        String sys = System.getProperty(key);
        if (sys != null) return sys;

        return props.getProperty(key);
    }

    public static String getBaseUrl()           { return get("base.url"); }
    public static String getPassword()          { return get("password"); }
    public static String getInstructorUsername() { return get("instructor.username"); }
    public static String getStudentUsername()    { return get("student.username"); }
}
