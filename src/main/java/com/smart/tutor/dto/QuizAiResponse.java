package com.smart.tutor.dto;

import java.util.List;

/** Top-level shape: { "questions": [ {...}, {...} ], "confidence": 0.0-1.0, "reasoning": "..." } */
public class QuizAiResponse implements ConfidenceAware, ExplainableResponse {

    private List<GeneratedQuestionDTO> questions;
    private Double confidence;
    private String reasoning;

    public QuizAiResponse() {}

    public List<GeneratedQuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<GeneratedQuestionDTO> questions) { this.questions = questions; }

    @Override
    public Double getConfidence() { return confidence; }
    @Override
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    @Override
    public String getReasoning() { return reasoning; }
    @Override
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }
}
