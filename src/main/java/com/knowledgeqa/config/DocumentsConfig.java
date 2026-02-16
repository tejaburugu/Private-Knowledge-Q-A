package com.knowledgeqa.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
@ConfigurationProperties(prefix = "app.documents")
public class DocumentsConfig {

    private String path = "./data/documents";
    private String maxFileSize = "5MB";

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(String maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public Path getPathAsPath() {
        return Path.of(path).toAbsolutePath().normalize();
    }
}
