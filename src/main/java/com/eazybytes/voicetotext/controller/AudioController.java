package com.eazybytes.voicetotext.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechOptions;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openai.models.audio.AudioResponseFormat;

@RestController
@RequestMapping("/api")
public class AudioController {
    private final TranscriptionModel transacriptionModel;

    private final TextToSpeechModel textToSpeechModel;
    
    public AudioController(TranscriptionModel transacriptionModel, TextToSpeechModel textToSpeechModel) {
        this.transacriptionModel = transacriptionModel;
        this.textToSpeechModel = textToSpeechModel;
    }

    @GetMapping ("/transcribe")
    public String transcribeAudio(@Value("classpath:test.m4a") Resource audioFile) {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(audioFile);
        AudioTranscriptionResponse response = transacriptionModel.call(prompt);
        return response.getResult().getOutput();
    }

    @GetMapping ("/transcribe-options")
    public String transcribeAudioWithOptions(@Value("classpath:test.m4a") Resource audioFile) {
        var audioTranscriptionResponse = transacriptionModel.call(
            new AudioTranscriptionPrompt(audioFile, 
                OpenAiAudioTranscriptionOptions.builder()
                .prompt("Talking about spring AI")
                .language("en")
                .temperature(0.55f)
                .responseFormat(AudioResponseFormat.VTT)
                .build()));
        return audioTranscriptionResponse.getResult().getOutput();
    }

    @GetMapping ("/speech")
    public String generateSpeech(@RequestParam("message") String message) throws IOException {
        byte[] audioBytes = textToSpeechModel.call(message);
        Path path = Paths.get("output_new.mp3");
        Files.write(path, audioBytes);
        return "MP3 saved successfully to " + path.toAbsolutePath().toString();
    }

    @GetMapping ("/speech-options")
    public String generateSpeechWithOptions(@RequestParam("message") String message) throws IOException {
        TextToSpeechResponse response = textToSpeechModel.call(
            new TextToSpeechPrompt(message, 
                TextToSpeechOptions.builder()
                .voice(OpenAiAudioSpeechOptions.Voice.NOVA.getValue())
                .speed(2.0)
                .format(OpenAiAudioSpeechOptions.AudioResponseFormat.MP3.getValue())
                .build()));
        Path path = Paths.get("speech_options.mp3");
        Files.write(path, response.getResult().getOutput());
        return "MP3 saved successfully to " + path.toAbsolutePath();
    }
}
