package com.knowledgeqa.service;

import com.knowledgeqa.config.DocumentsConfig;
import com.knowledgeqa.model.DocumentInfo;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Stream;

@Service
public class DocumentStorageService {

    private static final List<String> ALLOWED_EXTENSIONS = List.of(".txt", ".md", ".text", ".pdf");

    private final Path basePath;
    private final PdfTextExtractor pdfTextExtractor;

    public DocumentStorageService(DocumentsConfig config, PdfTextExtractor pdfTextExtractor) throws IOException {
        this.basePath = config.getPathAsPath();
        this.pdfTextExtractor = pdfTextExtractor;
        Files.createDirectories(basePath);
    }

    public DocumentInfo save(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        String originalName = Objects.requireNonNull(file.getOriginalFilename(), "filename");
        if (originalName.isBlank()) {
            throw new IllegalArgumentException("Filename is blank");
        }
        String lower = originalName.toLowerCase();
        boolean allowed = ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
        if (!allowed) {
            throw new IllegalArgumentException("Only .txt, .md, .text, or .pdf files are allowed");
        }

        String id = UUID.randomUUID().toString();
        Path target = basePath.resolve(id + "_" + sanitize(originalName));
        Files.write(target, file.getBytes());

        if (lower.endsWith(".pdf")) {
            String text = pdfTextExtractor.extractText(file.getBytes());
            Files.writeString(basePath.resolve(id + ".txt"), text, StandardCharsets.UTF_8);
        }

        return new DocumentInfo(id, originalName, file.getSize(), Instant.now());
    }

    public List<DocumentInfo> listAll() throws IOException {
        List<DocumentInfo> result = new ArrayList<>();
        try (Stream<Path> stream = Files.list(basePath)) {
            for (Path p : stream.toList()) {
                if (!Files.isRegularFile(p)) continue;
                String name = p.getFileName().toString();
                // Skip extracted text sidecar for PDFs (id.txt)
                if (name.endsWith(".txt") && name.indexOf('_') < 0) continue;
                int firstUnderscore = name.indexOf('_');
                if (firstUnderscore <= 0) continue;
                String id = name.substring(0, firstUnderscore);
                String displayName = name.substring(firstUnderscore + 1);
                long size = Files.size(p);
                Instant uploadedAt = Files.getLastModifiedTime(p).toInstant();
                result.add(new DocumentInfo(id, displayName, size, uploadedAt));
            }
        }
        result.sort(Comparator.comparing(DocumentInfo::uploadedAt).reversed());
        return result;
    }

    public String getContent(String id) throws IOException {
        Path file = findFile(id);
        String fileName = file.getFileName().toString();
        if (fileName.toLowerCase().endsWith(".pdf")) {
            Path textFile = basePath.resolve(id + ".txt");
            if (Files.exists(textFile)) {
                return Files.readString(textFile, StandardCharsets.UTF_8);
            }
            byte[] pdfBytes = Files.readAllBytes(file);
            String text = pdfTextExtractor.extractText(pdfBytes);
            Files.writeString(textFile, text, StandardCharsets.UTF_8);
            return text;
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    public Map<String, String> getAllContents() throws IOException {
        Map<String, String> out = new HashMap<>();
        for (DocumentInfo info : listAll()) {
            out.put(info.name(), getContent(info.id()));
        }
        return out;
    }

    public void delete(String id) throws IOException {
        Path file = findFile(id);
        Files.deleteIfExists(file);
        Files.deleteIfExists(basePath.resolve(id + ".txt"));
    }

    private Path findFile(String id) throws IOException {
        try (Stream<Path> stream = Files.list(basePath)) {
            Optional<Path> match = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().startsWith(id + "_"))
                    .findFirst();
            if (match.isEmpty()) {
                throw new NoSuchFileException("Document not found: " + id);
            }
            return match.get();
        }
    }

    private static String sanitize(String name) {
        return name.replace("..", "").replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
