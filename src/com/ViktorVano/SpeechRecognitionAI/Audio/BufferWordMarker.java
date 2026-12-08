package com.ViktorVano.SpeechRecognitionAI.Audio;

import java.io.PrintWriter;
import java.io.StringWriter;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;

public class BufferWordMarker {
    private int bufferMarker = 0;
    private int wordIndex = 0;

    public BufferWordMarker(int end, int wordIndex)
    {
        this.bufferMarker = end + 1;
        this.wordIndex = wordIndex;
        
        if(debugLog)
            logIntoFileIfExists("BufferWordMarker: constructor", "Created marker, buffer marker: " + bufferMarker + ", word index: " + wordIndex);
    }

    public int getBufferMarker() {
        return bufferMarker;
    }

    public int getWordIndex() {
        return wordIndex;
    }
}
