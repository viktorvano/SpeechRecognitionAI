package com.ViktorVano.SpeechRecognitionAI.Audio;

import com.ViktorVano.SpeechRecognitionAI.FFNN.NeuralNetworkThread;
import com.ViktorVano.SpeechRecognitionAI.GUI.SpeechRecognitionAI;
import com.ViktorVano.SpeechRecognitionAI.Tables.Orchestrator.OrchestratorRoutine;
import com.ViktorVano.SpeechRecognitionAI.Tables.Responses.WordResponse;
import com.sun.istack.internal.NotNull;
import javafx.collections.ObservableList;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.PrintWriter;
import java.io.StringWriter;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class AudioServer extends Thread{
    private int port;
    private boolean run = true;
    private byte buffer[] = new byte[1000000];
    private AudioCapture audioCapture;
    private SpeechRecognitionAI speechRecognitionAI;
    private NeuralNetworkThread neuralNetworkThread;
    private ObservableList<WordResponse> wordResponsesDatabase;

    //initialize socket and input stream
    private Socket		 socket = null;
    private ServerSocket server = null;
    private DataInputStream in  = null;
    private DataOutputStream out = null;

    public AudioServer(@NotNull SpeechRecognitionAI speechRecognitionAI,
                       @NotNull ObservableList<WordResponse> wordResponsesDatabase,
                       @NotNull AudioCapture audioCapture,
                       @NotNull NeuralNetworkThread neuralNetworkThread,
                       int port){
        this.port = port;
        this.audioCapture = audioCapture;
        this.speechRecognitionAI = speechRecognitionAI;
        this.neuralNetworkThread = neuralNetworkThread;
        this.wordResponsesDatabase = wordResponsesDatabase;
    }

    public void stopServer()
    {
        if(debugLog)
            logIntoFileIfExists("AudioServer: stopServer", "Stopping server");
        this.run = false;
        try {
            if(socket!=null)
                socket.close();
        } catch (Exception e) {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioServer: stopServer", sw.toString());
            }
            e.printStackTrace();
        }

        try {
            if(server!=null)
                server.close();
        } catch (Exception e) {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioServer: stopServer", sw.toString());
            }
            e.printStackTrace();
        }

        try {
            if(in!=null)
                in.close();
        } catch (Exception e) {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioServer: stopServer", sw.toString());
            }
            e.printStackTrace();
        }

        try {
            if(out!=null)
                out.close();
        } catch (Exception e) {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioServer: stopServer", sw.toString());
            }
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        if(debugLog)
            logIntoFileIfExists("AudioServer: run", "Starting server on port: " + port);
        super.run();
        while (run)
        {
            socket = null;
            server = null;
            in	 = null;
            out = null;

            // starts server and waits for a connection
            try
            {
                if(debugLog)
                    logIntoFileIfExists("AudioServer: run", "Creating server socket on port: " + port);
                server = new ServerSocket(port);
                System.out.println("Server started");
                if(debugLog)
                    logIntoFileIfExists("AudioServer: run", "Server started");

                System.out.println("Waiting for a client ...");
                if(debugLog)
                    logIntoFileIfExists("AudioServer: run", "Waiting for a client ...");

                socket = server.accept();
                System.out.println("Client accepted");
                if(debugLog)
                    logIntoFileIfExists("AudioServer: run", "Client accepted");
                socket.setSoTimeout(10000);
                socket.setSoLinger(true, 10);

                in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));

                out = new DataOutputStream(socket.getOutputStream());

                int length = 0;
                String receivedToken = "";
                try
                {
                    try
                    {
                        if(debugLog)
                            logIntoFileIfExists("AudioServer: run", "Reading token and length");
                        receivedToken = in.readUTF();
                        length = in.readInt();
                        System.out.println("Got the Size: " + length);
                        if(debugLog)
                            logIntoFileIfExists("AudioServer: run", "Got the Size: " + length);
                        if(receivedToken.equals(token))
                        {
                            if(debugLog)
                                logIntoFileIfExists("AudioServer: run", "Valid token received");
                            int bytesRead ;
                            int len = 0;
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            while (len<length && !socket.isClosed())
                            {
                                bytesRead = in.read(buffer, 0, (int)Math.min(buffer.length, length-len));
                                len = len + bytesRead;
                                byteArrayOutputStream.write(buffer, 0, bytesRead);
                            }
                            buffer = byteArrayOutputStream.toByteArray();
                        }else
                        {
                            try
                            {
                                if(debugLog)
                                    logIntoFileIfExists("AudioServer: run", "Invalid token received from IP: " + socket.getInetAddress());
                                int time = 500 + (int)(5000*Math.random());
                                if(debugLog)
                                    logIntoFileIfExists("AudioServer: run", "Timing out for an invalid Token for " + time + "ms.");
                                System.out.println("Timing out for an invalid Token for " + time + "ms.");
                                System.out.println("Imposter IP: " + socket.getInetAddress());
                                Thread.sleep(time);
                                if(!socket.isClosed())
                                {
                                    out.writeUTF("Imposter detected.");
                                    out.flush();
                                }
                                socket.close();
                                server.close();
                            }catch (Exception e)
                            {
                                if(debugLog)
                                {
                                    StringWriter sw = new StringWriter();
                                    e.printStackTrace(new PrintWriter(sw));
                                    logIntoFileIfExists("AudioServer: run", sw.toString());
                                }
                                e.printStackTrace();
                            }
                        }
                    } catch (IOException e) {
                        if(debugLog)
                        {
                            StringWriter sw = new StringWriter();
                            e.printStackTrace(new PrintWriter(sw));
                            logIntoFileIfExists("AudioServer: run", sw.toString());
                        }
                        e.printStackTrace();
                    }

                    if(buffer.length == length && useIpMic)
                    {
                        if(receivedToken.equals(token))
                        {
                            System.out.println("Recording received: " + buffer.length);
                            if(debugLog)
                                logIntoFileIfExists("AudioServer: run", "Recording received: " + buffer.length);
                            speechRecognitionAI.captureAudio();
                            audioCapture.setRecordedAudioBuffer(buffer, length);
                            while (audioCapture.isAudioRecorded())
                            {
                                try
                                {
                                    Thread.sleep(100);
                                }catch (Exception e)
                                {
                                    if(debugLog)
                                    {
                                        StringWriter sw = new StringWriter();
                                        e.printStackTrace(new PrintWriter(sw));
                                        logIntoFileIfExists("AudioServer: run", sw.toString());
                                    }
                                    e.printStackTrace();
                                }
                            }
                            String message = neuralNetworkThread.getRecognizedMessage();
                            String response = "";
                            if(entityRole.equalsIgnoreCase("Worker"))
                            {
                                for (WordResponse wordResponse : wordResponsesDatabase)
                                {
                                    if(message.contains(wordResponse.word))
                                    {
                                        if(response.length() == 0)
                                            response += wordResponse.response;
                                        else
                                            response += " " + wordResponse.response;
                                    }
                                }
                            }else
                            { // Orchestrator
                                RecordedAudio recordedAudio = new RecordedAudio();
                                recordedAudio.audioRecord = buffer;
                                recordedAudio.audioRecordLength = length;
                                int workerIndex = neuralNetworkThread.getWorkerWordIndex();
                                if(workerIndex == -1)
                                {
                                    response = "Orchestrator: No worker name recognized.";
                                }else
                                {
                                    OrchestratorRoutine orchestratorRoutine = new OrchestratorRoutine(
                                            recordedAudio,
                                            neuralNetworkThread.getRecognizedOrchestratorWorker(),
                                            neuralNetworkThread.getBufferWordMarker());
                                    orchestratorRoutine.start();
                                    try {
                                        orchestratorRoutine.join(); // Waits here until 'thread' has finished execution
                                        response = orchestratorRoutine.getWorkerMessage();
                                    } catch (InterruptedException e) {
                                        response = e.getMessage();
                                    }
                                }
                            }

                            String outputMessage;
                            if(response.length() == 0)
                                outputMessage = message;
                            else
                                outputMessage = response;

                            if(outputMessage.length() == 0)
                                outputMessage = "No words were recognized.";
                            if(debugLog)
                                logIntoFileIfExists("AudioServer: run", "Sending Response: " + outputMessage);
                            System.out.println("Sending Response: " + outputMessage);
                            out.writeUTF(outputMessage);
                            out.flush();
                        }
                        else
                        {
                            if(debugLog)
                                logIntoFileIfExists("AudioServer: run", "Invalid TOKEN.");
                            System.out.println("Invalid TOKEN.");
                            out.writeUTF("Invalid TOKEN.");
                            out.flush();
                        }
                    }else
                    {
                        if(buffer.length != length)
                        {
                            if(debugLog)
                                logIntoFileIfExists("AudioServer: run", "Error receiving a recording...");
                            System.out.println("Error receiving a recording...");
                            if(!socket.isClosed())
                            {
                                out.writeUTF("Error receiving a recording...");
                                out.flush();
                            }
                        }else if(!useIpMic)
                        {
                            if(debugLog)
                                logIntoFileIfExists("AudioServer: run", "Using Hardware Mic.");
                            System.out.println("Using Hardware Mic.");
                            if(!socket.isClosed())
                            {
                                out.writeUTF("Using Hardware Mic.");
                                out.flush();
                            }
                        }
                    }
                }
                catch(Exception e)
                {
                    if(debugLog)
                    {
                        StringWriter sw = new StringWriter();
                        e.printStackTrace(new PrintWriter(sw));
                        logIntoFileIfExists("AudioServer: run", sw.toString());
                    }
                    System.out.println(e);
                    e.printStackTrace();

                    try {
                        if (out != null && socket != null && !socket.isClosed()) {
                            out.writeUTF("Audio server processing error.");
                            out.flush();
                        }
                    } catch (IOException ioException) {
                        if(debugLog)
                        {
                            StringWriter sw = new StringWriter();
                            ioException.printStackTrace(new PrintWriter(sw));
                            logIntoFileIfExists("AudioServer: run", sw.toString());
                        }
                        ioException.printStackTrace();
                    }
                }

            }
            catch(Exception e)
            {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioServer: run", sw.toString());
                }
                System.out.println(e);
            }
            System.out.println("Closing connection");

            if(debugLog)
                logIntoFileIfExists("AudioServer: run", "Closing connection");

            try {
                if(socket!=null)
                    socket.close();
            } catch (Exception e) {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioServer: run", sw.toString());
                }
                e.printStackTrace();
            }

            try {
                if(server!=null)
                    server.close();
            } catch (Exception e) {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioServer: run", sw.toString());
                }
                e.printStackTrace();
            }

            try {
                if(in!=null)
                    in.close();
            } catch (Exception e) {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioServer: run", sw.toString());
                }
                e.printStackTrace();
            }

            try {
                if(out!=null)
                    out.close();
            } catch (Exception e) {
                if(debugLog)
                {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    logIntoFileIfExists("AudioServer: run", sw.toString());
                }
                e.printStackTrace();
            }
        }
        if(debugLog)
            logIntoFileIfExists("AudioServer: run", "Mic server stopped successfully.");
        System.out.println("Mic server stopped successfully.");
    }
}
