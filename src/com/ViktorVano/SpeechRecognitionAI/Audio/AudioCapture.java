package com.ViktorVano.SpeechRecognitionAI.Audio;

import com.sun.istack.internal.NotNull;
import javafx.scene.control.Alert;

import java.io.*;
import javax.sound.sampled.*;

import static com.ViktorVano.SpeechRecognitionAI.GUI.SpeechRecognitionAI.customPrompt;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Files.BooleanFile.saveBooleanToFile;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class AudioCapture {
    private AudioFormat adFormat;
    private TargetDataLine targetDataLine;
    private byte[] mainBuffer = new byte[1000000];
    private int mainBufferLength = 0;
    private int silenceCount = 0;
    private boolean audioRecorded = false;
    private boolean recordAudioFlag = true;

    SourceDataLine sourceLine;

    public AudioCapture() {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: constructor", "Initializing AudioCapture");
        captureAudio();
    }

    public void stopAudioCapture()
    {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: stopAudioCapture", "Stopping audio capture");
        this.recordAudioFlag = false;
    }

    public void setRecordedAudioBuffer(@NotNull byte[] audioBuffer, int bufferLength)
    {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: setRecordedAudioBuffer", "Setting audio buffer, length: " + bufferLength);
        this.mainBuffer = audioBuffer;
        this.mainBufferLength = bufferLength;
        this.audioRecorded = true;
    }

    private void captureAudio() {
        try {
            if(debugLog)
                logIntoFileIfExists("AudioCapture: captureAudio", "Starting audio capture");
            adFormat = AudioParameters.getAudioFormat();
            DataLine.Info dataLineInfo = new DataLine.Info(TargetDataLine.class, adFormat);
            targetDataLine = (TargetDataLine) AudioSystem.getLine(dataLineInfo);
            targetDataLine.open(adFormat);
            targetDataLine.start();

            CaptureThread captureThread = new CaptureThread();
            captureThread.start();
            System.out.println("Started listening.");
            if(debugLog)
                logIntoFileIfExists("AudioCapture: captureAudio", "Started listening.");
        } catch (Exception e) {
            e.printStackTrace();
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioCapture: captureAudio", sw.toString());
            }
            useIpMicOnly = true;
            useIpMic = true;
            saveBooleanToFile("useIpMic.dat", true);
            customPrompt("No Hardware Microphone", "Only IP Microphone can be used.", Alert.AlertType.WARNING);
        }
    }

    public boolean isAudioRecorded()
    {
        return audioRecorded;
    }

    public byte[] getRecord() {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: getRecord", "Getting audio record");
        if(audioRecorded)
            return mainBuffer;
        else
            return null;
    }

    public int getRecordLength()
    {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: getRecordLength", "Getting audio record length: " + mainBufferLength);
        return mainBufferLength;
    }

    public void clearRecord()
    {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: clearRecord", "Clearing audio record");
        mainBuffer = new byte[1000000];
        mainBufferLength = 0;
        silenceCount = 0;
        audioRecorded = false;
        System.out.println("Listening again");
        if(debugLog)
            logIntoFileIfExists("AudioCapture: clearRecord", "Listening again");
    }

    public void playRecord()
    {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: playRecord", "Playing audio record, length: " + mainBufferLength);
        PlayThread playThread;
        InputStream byteInputStream;
        DataLine.Info dataLineInfo = new DataLine.Info(SourceDataLine.class, adFormat);
        System.out.println("Playing: " + mainBufferLength);
        if(debugLog)
            logIntoFileIfExists("AudioCapture: playRecord", "Playing: " + mainBufferLength);
        try {
            byteInputStream = new ByteArrayInputStream(mainBuffer);
            AudioInputStream inputStream = new AudioInputStream(byteInputStream, adFormat, mainBufferLength / adFormat.getFrameSize());
            sourceLine = (SourceDataLine) AudioSystem.getLine(dataLineInfo);
            sourceLine.open(adFormat);
            sourceLine.start();
            playThread = new PlayThread(inputStream);
            playThread.start();
            while (playThread.isAlive())
            {
                try{
                    Thread.sleep(100);
                }catch (Exception e)
                {
                    System.out.println("Cannot sleep");
                    if(debugLog)
                        logIntoFileIfExists("AudioCapture: playRecord", "Cannot sleep");
                }
            }
            sourceLine.stop();
            sourceLine.close();
            System.out.println("Recording played.");
            if(debugLog)
                logIntoFileIfExists("AudioCapture: playRecord", "Recording played.");
        } catch (Exception e) {
            if(debugLog)
                logIntoFileIfExists("AudioCapture: playRecord", "Error playing audio: " + e);
            System.out.println(e);
            System.exit(0);
        }
    }

    public void playRecord(RecordedAudio recordedAudio)
    {
        if(debugLog)
            logIntoFileIfExists("AudioCapture: playRecord", "Playing recorded audio, length: " + recordedAudio.audioRecordLength);
        PlayThread playThread;
        InputStream byteInputStream;
        DataLine.Info dataLineInfo = new DataLine.Info(SourceDataLine.class, adFormat);
        System.out.println("Playing: " + recordedAudio.audioRecordLength);
        if(debugLog)
            logIntoFileIfExists("AudioCapture: playRecord", "Playing: " + recordedAudio.audioRecordLength);
        try {
            byteInputStream = new ByteArrayInputStream(recordedAudio.audioRecord);
            AudioInputStream inputStream = new AudioInputStream(byteInputStream, adFormat, recordedAudio.audioRecordLength / adFormat.getFrameSize());
            sourceLine = (SourceDataLine) AudioSystem.getLine(dataLineInfo);
            sourceLine.open(adFormat);
            sourceLine.start();
            playThread = new PlayThread(inputStream);
            playThread.start();
            while (playThread.isAlive())
            {
                try{
                    Thread.sleep(100);
                }catch (Exception e)
                {
                    System.out.println("Cannot sleep");
                    if(debugLog)
                        logIntoFileIfExists("AudioCapture: playRecord", "Cannot sleep");
                }
            }
            sourceLine.stop();
            sourceLine.close();
            System.out.println("Recording played.");
            if(debugLog)
                logIntoFileIfExists("AudioCapture: playRecord", "Recording played.");
        } catch (Exception e) {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioCapture: playRecord", sw.toString());
            }
            System.out.println("playRecord: " + e);
            e.printStackTrace();
            customPrompt("Problem playing audio", e.toString(), Alert.AlertType.WARNING);
        }
    }

    class CaptureThread extends Thread {

        byte[] tempCaptureBuffer = new byte[(int)AudioParameters.sampleRate];

        public void run()
        {
            try
            {
                if(debugLog)
                    logIntoFileIfExists("AudioCapture: CaptureThread.run", "Starting capture thread");
                while (recordAudioFlag)
                {
                    if(!useIpMic)
                    {
                        int cnt = targetDataLine.read(tempCaptureBuffer, 0, tempCaptureBuffer.length);
                        if (cnt > 0 && mainBufferLength < 980000)
                        {
                            boolean addRecording = false;
                            for(int i = 0; i< tempCaptureBuffer.length; i+=2)
                            {
                                if(Math.abs(tempCaptureBuffer[i] + tempCaptureBuffer[i+1]*256) > recorderThreshold) {
                                    addRecording = true;
                                    break;
                                }
                            }

                            if(addRecording && !audioRecorded)
                            {
                                System.out.println("Adding a packet");
                                if(debugLog)
                                    logIntoFileIfExists("AudioCapture: CaptureThread.run", "Adding a packet");
                                for(int i = 0; i< tempCaptureBuffer.length; i++)
                                {
                                    mainBuffer[i + mainBufferLength] = tempCaptureBuffer[i];
                                }
                                mainBufferLength += cnt;
                                System.out.println("Main Buffer Length: " + mainBufferLength);
                                if(debugLog)
                                    logIntoFileIfExists("AudioCapture: CaptureThread.run", "Main Buffer Length: " + mainBufferLength);
                                silenceCount = 0;
                            }else if(mainBufferLength > 0 && silenceCount < 2 && mainBufferLength < 950000)
                            {
                                for(int i = 0; i< tempCaptureBuffer.length; i++)
                                {
                                    mainBuffer[i + mainBufferLength] = tempCaptureBuffer[i];
                                }
                                mainBufferLength += cnt;
                                System.out.println("Main Buffer Length: " + mainBufferLength);
                                if(debugLog)
                                    logIntoFileIfExists("AudioCapture: CaptureThread.run", "Main Buffer Length: " + mainBufferLength);
                                silenceCount ++;
                            }else if (mainBufferLength > 0 && !audioRecorded)
                            {
                                audioRecorded = true;
                                System.out.println("Recording stopped.");
                                if(debugLog)
                                    logIntoFileIfExists("AudioCapture: CaptureThread.run", "Recording stopped.");
                            }

                        }else if(mainBufferLength >= 980000 && !audioRecorded)
                        {
                            audioRecorded = true;
                            System.out.println("Buffer is full. Recording stopped.");
                            if(debugLog)
                                logIntoFileIfExists("AudioCapture: CaptureThread.run", "Buffer is full. Recording stopped.");
                        }
                    }
                    else
                    {
                        try{
                            Thread.sleep(50);
                        }catch (Exception e)
                        {
                            e.printStackTrace();
                            if(debugLog)
                            {
                                StringWriter sw = new StringWriter();
                                e.printStackTrace(new PrintWriter(sw));
                                logIntoFileIfExists("AudioCapture: CaptureThread.run", sw.toString());
                            }
                        }
                    }
                }
            } catch (Exception e)
            {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioCapture: CaptureThread.run", sw.toString());
                }
                System.out.println("CaptureThread::run()" + e);
                System.exit(0);
            }
            targetDataLine.close();
            System.out.println("Audio recording stopped.");
            if(debugLog)
                logIntoFileIfExists("AudioCapture: CaptureThread.run", "Audio recording stopped.");
        }
    }

    class PlayThread extends Thread {

        byte[] tempPlayBuffer = new byte[1000000];

        private AudioInputStream inputStream;

        public PlayThread(AudioInputStream inputStream)
        {
            this.inputStream = inputStream;
        }

        public void run() {
            try {
                int cnt;
                while ((cnt = inputStream.read(tempPlayBuffer, 0, tempPlayBuffer.length)) != -1) {
                    if (cnt > 0) {
                        System.out.println("Played message length: " + cnt);
                        if(debugLog)
                            logIntoFileIfExists("AudioCapture: PlayThread.run", "Played message length: " + cnt);
                        sourceLine.write(tempPlayBuffer, 0, cnt);
                    }
                }
                while (sourceLine.isRunning())
                {
                    try{
                        Thread.sleep(250);
                    }catch (Exception e)
                    {
                        System.out.println("Cannot sleep");
                        if(debugLog)
                            logIntoFileIfExists("AudioCapture: PlayThread.run", "Cannot sleep");
                    }
                }
                inputStream.close();
            } catch (Exception e) {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioCapture: PlayThread.run", sw.toString());
                }
                System.out.println("PlayThread: " + e);
                e.printStackTrace();
                customPrompt("Problem playing audio", e.toString(), Alert.AlertType.WARNING);
            }
        }
    }
}
