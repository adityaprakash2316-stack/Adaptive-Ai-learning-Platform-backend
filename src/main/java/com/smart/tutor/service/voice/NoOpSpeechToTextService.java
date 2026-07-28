package com.smart.tutor.service.voice;

import org.springframework.stereotype.Component;

/**
 * Default bean so the application context loads even with no voice provider
 * configured. Replace with a real implementation (and remove @Component here,
 * or mark it @ConditionalOnMissingBean) once you wire up Whisper/Google STT.
 */
@Component
public class NoOpSpeechToTextService implements SpeechToTextService {

    @Override
    public String transcribe(byte[] audioBytes, String mimeType) {
        throw new UnsupportedOperationException(
                "Voice input is not configured yet. Implement SpeechToTextService against a real provider "
                        + "(e.g. Whisper API) and register it as the primary Spring bean.");
    }
}
