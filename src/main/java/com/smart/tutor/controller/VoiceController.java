package com.smart.tutor.controller;

import com.smart.tutor.dto.SpeechInputDTO;
import com.smart.tutor.dto.SpeechOutputDTO;
import com.smart.tutor.service.TutoringService;
import com.smart.tutor.service.voice.SpeechToTextService;
import com.smart.tutor.service.voice.TextToSpeechService;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;

/**
 * Demonstrates the intended voice pipeline: audio -> STT -> TutoringService
 * (unchanged) -> TTS -> audio. Currently backed by no-op services, so these
 * endpoints return 501 until a real provider is configured -- but the
 * architecture requires no changes to TutoringService when that happens.
 */
@RestController
@RequestMapping("/api/voice")
@CrossOrigin(origins = "*")
public class VoiceController {

    private final SpeechToTextService speechToTextService;
    private final TextToSpeechService textToSpeechService;
    private final TutoringService tutoringService;

    public VoiceController(SpeechToTextService speechToTextService,
                            TextToSpeechService textToSpeechService,
                            TutoringService tutoringService) {
        this.speechToTextService = speechToTextService;
        this.textToSpeechService = textToSpeechService;
        this.tutoringService = tutoringService;
    }

    @PostMapping("/turn")
    public SpeechOutputDTO handleVoiceTurn(@RequestBody SpeechInputDTO input) {
        byte[] audioBytes = Base64.getDecoder().decode(input.getAudioBase64());
        String transcribed = speechToTextService.transcribe(audioBytes, input.getMimeType());

        var turnResponse = tutoringService.handleStudentTurn(input.getSessionId(), transcribed);

        byte[] audioReply = textToSpeechService.synthesize(turnResponse.getAiMessage(), "default");

        SpeechOutputDTO output = new SpeechOutputDTO();
        output.setTranscribedText(transcribed);
        output.setAudioBase64(Base64.getEncoder().encodeToString(audioReply));
        output.setMimeType("audio/mpeg");
        return output;
    }
}
