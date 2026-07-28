package com.smart.tutor.service.voice;

import org.springframework.stereotype.Component;

@Component
public class NoOpTextToSpeechService implements TextToSpeechService {

    @Override
    public byte[] synthesize(String text, String voiceId) {
        throw new UnsupportedOperationException(
                "Voice output is not configured yet. Implement TextToSpeechService against a real provider "
                        + "(e.g. ElevenLabs) and register it as the primary Spring bean.");
    }
}
