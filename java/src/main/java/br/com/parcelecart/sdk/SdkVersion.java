package br.com.parcelecart.sdk;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Versão do SDK, lida do {@code version.properties} preenchido pelo Maven. */
final class SdkVersion {

    static final String VERSION = load();

    static final String USER_AGENT = "parcelecart-sdk-java/" + VERSION;

    private SdkVersion() {
    }

    private static String load() {
        try (InputStream in = SdkVersion.class.getResourceAsStream("version.properties")) {
            if (in == null) {
                return "desconhecida";
            }
            Properties properties = new Properties();
            properties.load(in);
            String version = properties.getProperty("version", "").trim();
            return version.isEmpty() || version.startsWith("${") ? "desconhecida" : version;
        } catch (IOException e) {
            return "desconhecida";
        }
    }
}
