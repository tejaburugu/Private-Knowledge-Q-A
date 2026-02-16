package com.knowledgeqa.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads .env from the working directory into system properties so OPENAI_API_KEY
 * (and others) work when you run the JAR without setting env vars in the shell.
 */
public final class EnvLoader {

    public static void load() {
        Path dotEnv = Path.of("").toAbsolutePath().resolve(".env");
        if (!Files.isRegularFile(dotEnv)) return;
        try {
            for (String line : Files.readAllLines(dotEnv)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2)
                    value = value.substring(1, value.length() - 1).replace("\\\"", "\"");
                if (!key.isEmpty() && !value.isEmpty())
                    System.setProperty(key, value);
            }
        } catch (IOException ignored) {
        }
    }
}
