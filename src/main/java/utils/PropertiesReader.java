package utils;

import java.io.InputStream;
import java.util.Properties;

public class PropertiesReader {

    private static final Properties P = new Properties();

    static {
        try (InputStream in = PropertiesReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) P.load(in);
            else throw new RuntimeException("config.properties not found");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public String get(String key) {
        return System.getProperty(key, P.getProperty(key));
    }

    public String getUrl() {
        return get("baseUrl");
    }
}
