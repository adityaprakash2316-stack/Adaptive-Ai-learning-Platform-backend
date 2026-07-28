package com.smart.tutor.dto;

public class SpeechOutputDTO {
    private String audioBase64;
    private String mimeType;
    private String transcribedText;

    public SpeechOutputDTO() {}

    public String getAudioBase64() { return audioBase64; }
    public void setAudioBase64(String audioBase64) { this.audioBase64 = audioBase64; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public String getTranscribedText() { return transcribedText; }
    public void setTranscribedText(String transcribedText) { this.transcribedText = transcribedText; }
}
