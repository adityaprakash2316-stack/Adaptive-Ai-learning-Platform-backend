package com.smart.tutor.dto;

public class MisconceptionExplanation {

    private String misconception;
    private String explanation;
    private String alternativeExample;

    public MisconceptionExplanation() {}

    public String getMisconception() { return misconception; }
    public void setMisconception(String misconception) { this.misconception = misconception; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getAlternativeExample() { return alternativeExample; }
    public void setAlternativeExample(String alternativeExample) { this.alternativeExample = alternativeExample; }
}
