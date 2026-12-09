package com.ViktorVano.SpeechRecognitionAI.Audio;

import javax.sound.sampled.AudioFormat;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class AudioParameters {
    public static final float sampleRate = 22000.0F;
    public static final int sampleInBits = 16;
    public static AudioFormat getAudioFormat() {
        if(debugLog)
            logIntoFileIfExists("AudioParameters: getAudioFormat", "Getting audio format");
        int channels = 1;
        boolean signed = true;
        boolean bigEndian = false;
        AudioFormat format = new AudioFormat(sampleRate, sampleInBits, channels, signed, bigEndian);
        if(debugLog)
            logIntoFileIfExists("AudioParameters: getAudioFormat", "Audio format created successfully");
        return format;
    }
}
