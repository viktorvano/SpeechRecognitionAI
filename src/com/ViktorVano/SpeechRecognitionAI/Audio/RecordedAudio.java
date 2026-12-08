package com.ViktorVano.SpeechRecognitionAI.Audio;

import java.io.Serializable;
import java.io.PrintWriter;
import java.io.StringWriter;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;

public class RecordedAudio implements Serializable {
    public byte[] audioRecord;
    public int audioRecordLength;
    public String name = "";
    
    public RecordedAudio()
    {
        if(debugLog)
            logIntoFileIfExists("RecordedAudio: constructor", "Created recorded audio");
    }
}
