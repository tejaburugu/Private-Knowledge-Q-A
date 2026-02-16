package com.knowledgeqa.model;

import java.util.List;

public record AnswerResponse(String answer, List<SourceAttribution> sources) {}
