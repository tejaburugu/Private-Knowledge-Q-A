package com.knowledgeqa.service;

import com.knowledgeqa.model.AnswerResponse;
import com.knowledgeqa.model.SourceAttribution;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class QaService {

    private static final int MAX_EXCERPT_LENGTH = 600;
    private static final int MAX_SOURCES = 3;
    private static final int SECTION_HEADING_MAX_LEN = 60;
    private static final int MAX_CONTEXT_CHARS = 6000;

    private final LlmService llmService;

    public QaService(LlmService llmService) {
        this.llmService = llmService;
    }

    public AnswerResponse answer(String question, Map<String, String> documentContents) {
        if (question == null || question.isBlank()) {
            return new AnswerResponse("Please ask a question.", List.of());
        }
        if (documentContents == null || documentContents.isEmpty()) {
            return new AnswerResponse("No documents have been uploaded yet. Upload some text documents first.", List.of());
        }

        List<String> queryTerms = tokenize(question);
        if (queryTerms.isEmpty()) {
            return new AnswerResponse("Could not understand the question. Try using specific words from your documents.", List.of());
        }

        String questionLower = question.toLowerCase().trim();
        String phrase = queryTerms.stream().collect(Collectors.joining(" "));

        List<ScoredExcerpt> scored = new ArrayList<>();
        for (Map.Entry<String, String> e : documentContents.entrySet()) {
            String docName = e.getKey();
            String content = e.getValue();
            List<String> chunks = splitIntoSectionChunks(content, queryTerms);
            for (String chunk : chunks) {
                if (chunk.isBlank()) continue;
                int score = scoreRelevance(chunk, queryTerms, questionLower, phrase);
                if (score > 0) {
                    scored.add(new ScoredExcerpt(docName, chunk, score));
                }
            }
        }

        scored.sort(Comparator.comparingInt(ScoredExcerpt::score).reversed());
        List<ScoredExcerpt> top = scored.stream().limit(MAX_SOURCES).toList();

        if (top.isEmpty()) {
            return new AnswerResponse(
                    "No relevant passages were found in your documents for that question. Try rephrasing or adding more documents.",
                    List.of());
        }

        int bestScore = top.get(0).score();
        boolean strongMatch = bestScore >= 15 || (phrase.length() >= 3 && top.get(0).excerpt().toLowerCase().contains(phrase));
        List<ScoredExcerpt> toShow = strongMatch && top.size() > 1 && top.get(1).score() < bestScore - 5
                ? List.of(top.get(0))
                : top;

        List<SourceAttribution> sources = toShow.stream()
                .map(s -> new SourceAttribution(s.documentName, truncateExcerpt(s.excerpt)))
                .toList();

        String contextForLlm = toShow.stream()
                .map(s -> "[" + s.documentName() + "]\n" + s.excerpt())
                .collect(Collectors.joining("\n\n"));
        if (contextForLlm.length() > MAX_CONTEXT_CHARS) {
            contextForLlm = contextForLlm.substring(0, MAX_CONTEXT_CHARS) + "\n…";
        }

        String answer;
        if (llmService.isConfigured()) {
            String generated = llmService.generateAnswer(contextForLlm, question);
            answer = (generated != null && !generated.isBlank()) ? generated : buildExcerptAnswer(toShow);
        } else {
            answer = buildExcerptAnswer(toShow);
        }

        return new AnswerResponse(answer, sources);
    }

    private static String buildExcerptAnswer(List<ScoredExcerpt> toShow) {
        return toShow.stream()
                .map(ScoredExcerpt::excerpt)
                .map(QaService::truncateExcerpt)
                .collect(Collectors.joining("\n\n"));
    }

    private static List<String> tokenize(String text) {
        Pattern p = Pattern.compile("\\p{IsAlphabetic}+", Pattern.UNICODE_CHARACTER_CLASS);
        return p.matcher(text.toLowerCase()).results()
                .map(m -> m.group().toLowerCase())
                .filter(s -> s.length() > 1)
                .distinct()
                .toList();
    }

    /**
     * Split by section headings (short lines that look like "Work Experience", "Education", etc.)
     * so each section is one chunk and we can return exactly the right part of the document.
     */
    private static List<String> splitIntoSectionChunks(String content, List<String> queryTerms) {
        List<String> chunks = new ArrayList<>();
        String[] lines = content.split("\\n");
        StringBuilder current = new StringBuilder();
        for (String rawLine : lines) {
            String line = rawLine.trim();
            boolean isSectionStart = isSectionHeading(line, queryTerms);
            if (isSectionStart && current.length() > 0) {
                String chunk = current.toString().trim();
                if (chunk.length() >= 20) chunks.add(chunk);
                current.setLength(0);
            }
            if (current.length() > 0) current.append("\n");
            current.append(rawLine);
        }
        if (current.length() > 0) {
            String chunk = current.toString().trim();
            if (chunk.length() >= 20) chunks.add(chunk);
        }
        if (chunks.isEmpty()) {
            return splitIntoFallbackChunks(content);
        }
        return chunks;
    }

    private static boolean isSectionHeading(String line, List<String> queryTerms) {
        if (line.isEmpty() || line.length() > SECTION_HEADING_MAX_LEN) return false;
        String lower = line.toLowerCase();
        for (String term : queryTerms) {
            if (term.length() >= 3 && (lower.startsWith(term) || lower.contains(" " + term) || lower.equals(term))) return true;
        }
        return lower.matches(".*\\b(experience|education|skills|summary|contact|projects?|certifications?|awards?|references?)\\b.*");
    }

    private static List<String> splitIntoFallbackChunks(String content) {
        List<String> chunks = new ArrayList<>();
        String[] lines = content.split("\\n");
        StringBuilder block = new StringBuilder();
        int lineCount = 0;
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                if (block.length() > 0) {
                    chunks.add(block.toString().trim());
                    block.setLength(0);
                    lineCount = 0;
                }
                continue;
            }
            if (block.length() > 0) block.append("\n");
            block.append(line);
            lineCount++;
            if (lineCount >= 12 || block.length() >= 800) {
                chunks.add(block.toString().trim());
                block.setLength(0);
                lineCount = 0;
            }
        }
        if (block.length() > 0) chunks.add(block.toString().trim());
        return chunks.isEmpty() ? List.of(content) : chunks;
    }

    private static int scoreRelevance(String chunk, List<String> queryTerms, String questionLower, String phrase) {
        String lower = chunk.toLowerCase();
        int score = 0;
        for (String term : queryTerms) {
            if (!lower.contains(term)) continue;
            score += 3;
            if (lower.startsWith(term) || lower.contains("\n" + term) || lower.contains(" " + term + " ")) score += 4;
        }
        if (phrase.length() >= 2 && lower.contains(phrase)) score += 12;
        if (lower.startsWith(phrase) || lower.contains("\n" + phrase)) score += 15;
        if (questionLower.length() >= 3 && lower.contains(questionLower)) score += 10;
        return score;
    }

    private static String truncateExcerpt(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() <= MAX_EXCERPT_LENGTH) return s;
        int cut = s.lastIndexOf(' ', MAX_EXCERPT_LENGTH);
        if (cut <= 0) cut = MAX_EXCERPT_LENGTH;
        return s.substring(0, cut).trim() + "…";
    }

    private record ScoredExcerpt(String documentName, String excerpt, int score) {}
}
