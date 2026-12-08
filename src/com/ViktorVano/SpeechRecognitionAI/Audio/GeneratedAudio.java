package com.ViktorVano.SpeechRecognitionAI.Audio;

import java.io.PrintWriter;
import java.io.StringWriter;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;

public class GeneratedAudio{
    public float loss = 1000000.0f;
    public final int wordIndex;
    public RecordedAudio recordedAudio;
    public GeneratedAudio(RecordedAudio recordedAudio, int wordIndex)
    {
        this.recordedAudio = recordedAudio;
        this.wordIndex = wordIndex;
        
        if(debugLog)
            logIntoFileIfExists("GeneratedAudio: constructor", "Created generated audio, word index: " + wordIndex);
    }
}
