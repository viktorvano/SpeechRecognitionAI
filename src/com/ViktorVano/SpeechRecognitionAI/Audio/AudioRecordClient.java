package com.ViktorVano.SpeechRecognitionAI.Audio;

import com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters;

import java.net.*;
import java.io.*;
import java.io.PrintWriter;
import java.io.StringWriter;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.debugLog;

public class AudioRecordClient {
    // initialize socket and input output streams
    private Socket socket            = null;
    private DataOutputStream out     = null;
    private DataInputStream in     = null;
    private String response = "";
    private boolean gotResponse = false;
    private boolean isClientBusy = false;

    // constructor to put ip address and port
    public AudioRecordClient(String address, int port, byte[] buffer, int length)
    {
        if(debugLog)
            logIntoFileIfExists("AudioRecordClient: constructor", "Creating client for address: " + address + ", port: " + port);
            
        isClientBusy = true;
        // establish a connection
        try
        {
            socket = new Socket();
            socket.connect(new InetSocketAddress(address, port), 20000);
            socket.setSoTimeout(20000);
            System.out.println("Connected");

            if(debugLog)
                logIntoFileIfExists("AudioRecordClient: constructor", "Connected");
                
            out = new DataOutputStream(socket.getOutputStream());

            in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        }
        catch(UnknownHostException u)
        {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                u.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioRecordClient: constructor", sw.toString());
            }
            System.out.println(u);
        }
        catch(IOException i)
        {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                i.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioRecordClient: constructor", sw.toString());
            }
            System.out.println(i);
        }

        try
        {
            // write the message we want to send
            if(buffer != null)
            {
                InputStream inn = new ByteArrayInputStream(buffer);
                out.writeUTF(Parameters.token);
                out.writeInt(length);
                int len;
                byte[] b = new byte[1024];
                while ((len = inn.read(b)) != -1) {
                    out.write(b, 0, len);
                }
                out.flush();
            }
        }
        catch(Exception e)
        {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioRecordClient: constructor", sw.toString());
            }
            e.printStackTrace();
        }

        response = "";
        try{
            System.out.println("Waiting for a response");
            if(debugLog)
                logIntoFileIfExists("AudioRecordClient: constructor", "Waiting for a response");
            response = in.readUTF();
            gotResponse = true;
            if(debugLog)
                logIntoFileIfExists("AudioRecordClient: constructor", "Received response: " + response);
        }catch (Exception e)
        {
            gotResponse = false;
            if(debugLog)
                logIntoFileIfExists("AudioRecordClient: constructor", "Connection timed out");
            System.out.println("AudioRecordClient: Connection timed out.");
        }
        System.out.println("Worker response: " + response);
        if(debugLog)
            logIntoFileIfExists("AudioRecordClient: constructor", "Worker response: " + response);

        try {
            if(socket!=null)
                socket.close();
        } catch (Exception e) {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioRecordClient: constructor", sw.toString());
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
                logIntoFileIfExists("AudioRecordClient: constructor", sw.toString());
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
                logIntoFileIfExists("AudioRecordClient: constructor", sw.toString());
            }
            e.printStackTrace();
        }
        isClientBusy = false;
    }

    public boolean isClientBusy() {
        return isClientBusy;
    }

    public boolean gotResponse() {
        return gotResponse;
    }

    public String getResponse() {
        return response;
    }
}
