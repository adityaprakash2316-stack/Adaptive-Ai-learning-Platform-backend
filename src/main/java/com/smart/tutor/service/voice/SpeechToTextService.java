package com.smart.tutor.service.voice;

/**
 * Voice pipeline stage 1: audio -> text. Implement against a real provider
 * (Whisper API, Google Speech-to-Text, etc.) and swap it in as the Spring
 * bean; TutoringController would then accept audio and call this instead of
 * requiring typed text, with zero changes to TutoringService's state machine.
 */
public interface SpeechToTextService {
    String transcribe(byte[] audioBytes, String mimeType);
}
