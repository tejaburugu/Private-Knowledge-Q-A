package com.knowledgeqa.model;

import java.time.Instant;

public record DocumentInfo(String id, String name, long sizeBytes, Instant uploadedAt) {}
