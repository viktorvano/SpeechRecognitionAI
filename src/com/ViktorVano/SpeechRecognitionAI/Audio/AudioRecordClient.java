package com.ViktorVano.SpeechRecognitionAI.Audio;

import com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class AudioRecordClient {
    private Socket socket = null;
    private DataOutputStream out = null;
    private DataInputStream in = null;
    private String response = "";
    private boolean gotResponse = false;
    private boolean isClientBusy = false;

    public AudioRecordClient(String address, int port, byte[] buffer, int length) {
        if (debugLog) {
            logIntoFileIfExists("AudioRecordClient: constructor",
                    "Creating client for address: " + address + ", port: " + port);
        }

        isClientBusy = true;
        try {
            if (!connect(address, port)) {
                return;
            }

            if (buffer != null && length > 0) {
                if (!sendAudio(buffer, length)) {
                    return;
                }
            }

            readResponse();
        } finally {
            closeQuietly();
            isClientBusy = false;
        }
    }

    private boolean connect(String address, int port) {
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(address, port), 20000);
            socket.setSoTimeout(20000);
            out = new DataOutputStream(socket.getOutputStream());
            in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));

            System.out.println("Connected");
            if (debugLog) {
                logIntoFileIfExists("AudioRecordClient: connect", "Connected");
            }
            return true;
        } catch (UnknownHostException u) {
            logException("AudioRecordClient: connect", u);
            System.out.println(u);
            return false;
        } catch (IOException i) {
            logException("AudioRecordClient: connect", i);
            System.out.println(i);
            return false;
        }
    }

    private boolean sendAudio(byte[] buffer, int length) {
        try {
            InputStream inn = new ByteArrayInputStream(buffer);
            out.writeUTF(Parameters.token);
            out.writeInt(length);

            int remaining = length;
            byte[] b = new byte[8192];
            int len;
            while (remaining > 0 && (len = inn.read(b, 0, Math.min(b.length, remaining))) != -1) {
                out.write(b, 0, len);
                remaining -= len;
            }
            out.flush();
            return true;
        } catch (IOException e) {
            logException("AudioRecordClient: sendAudio", e);
            e.printStackTrace();
            return false;
        }
    }

    private void readResponse() {
        response = "";
        gotResponse = false;
        try {
            System.out.println("Waiting for a response");
            if (debugLog) {
                logIntoFileIfExists("AudioRecordClient: readResponse", "Waiting for a response");
            }
            response = in.readUTF();
            gotResponse = true;
            if (debugLog) {
                logIntoFileIfExists("AudioRecordClient: readResponse", "Received response: " + response);
            }
        } catch (Exception e) {
            gotResponse = false;
            if (debugLog) {
                logIntoFileIfExists("AudioRecordClient: readResponse", "Connection timed out or closed");
            }
            System.out.println("AudioRecordClient: Connection timed out or closed.");
        }
        System.out.println("Worker response: " + response);
        if (debugLog) {
            logIntoFileIfExists("AudioRecordClient: readResponse", "Worker response: " + response);
        }
    }

    private void closeQuietly() {
        closeStream(in, "in");
        closeStream(out, "out");
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e) {
                logException("AudioRecordClient: closeQuietly(socket)", e);
                e.printStackTrace();
            }
        }
    }

    private void closeStream(Closeable closeable, String name) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                logException("AudioRecordClient: closeQuietly(" + name + ")", e);
                e.printStackTrace();
            }
        }
    }

    private void logException(String source, Exception e) {
        if (debugLog) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            logIntoFileIfExists(source, sw.toString());
        }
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