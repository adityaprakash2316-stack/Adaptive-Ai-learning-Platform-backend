package com.smart.tutor.service.voice;

/**
 * Voice pipeline stage 3: text -> audio. Takes the same TutoringTurnResponse
 * text that would otherwise render in a chat bubble and synthesizes speech.
 * Implement against ElevenLabs / Google TTS / etc. and swap the bean in.
 */
public interface TextToSpeechService {
    byte[] synthesize(String text, String voiceId);
}
