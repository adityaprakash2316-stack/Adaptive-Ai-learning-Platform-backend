package com.smart.tutor.dto;

import java.util.List;

public class GeneratedQuestionDTO {

    private String type;         // MCQ, CODING, SCENARIO, FILL_IN_BLANK, INTERVIEW
    private String difficulty;   // EASY, MEDIUM, HARD
    private String questionText;
    private List<String> options; // null/empty for non-MCQ
    private String correctAnswer;
    private String explanation;
    private String styleTag;     // e.g. "Google-style", "System Design" -- interview questions only

    public GeneratedQuestionDTO() {}

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getStyleTag() { return styleTag; }
    public void setStyleTag(String styleTag) { this.styleTag = styleTag; }
}
