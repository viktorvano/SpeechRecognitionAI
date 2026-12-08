package com.ViktorVano.SpeechRecognitionAI.Audio;

import javafx.scene.control.Alert;
import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class AudioPlayer extends Thread {
    private RecordedAudio record;
    private AudioCapture audio;
    private AudioFormat audioFormat;

    public AudioPlayer(AudioCapture audioCapture, RecordedAudio recordedAudio)
    {
        if(debugLog)
            logIntoFileIfExists("AudioPlayer: constructor", "Creating audio player");
        this.audio = audioCapture;
        this.record = recordedAudio;
        this.audioFormat = AudioParameters.getAudioFormat();
    }

    @Override
    public void run() {
        if(debugLog)
            logIntoFileIfExists("AudioPlayer: run", "Starting audio playback");
        super.run();
        audio.playRecord(record);
        if(debugLog)
            logIntoFileIfExists("AudioPlayer: run", "Audio playback completed");
    }
}
