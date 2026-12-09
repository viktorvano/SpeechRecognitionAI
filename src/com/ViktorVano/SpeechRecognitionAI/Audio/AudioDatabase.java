package com.ViktorVano.SpeechRecognitionAI.Audio;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class AudioDatabase {
    public static void saveDatabase(ObservableList<RecordedAudio> Database)
    {
        if(debugLog)
            logIntoFileIfExists("AudioDatabase: saveDatabase", "Saving database with " + Database.size() + " entries");
            
        try
        {
            String fileSeparator = System.getProperty("file.separator");
            File file = new File("res" + fileSeparator + "database.dat");
            file.createNewFile();
            FileOutputStream f = new FileOutputStream(file);
            ObjectOutputStream o = new ObjectOutputStream(f);
            for(RecordedAudio r : Database)
                o.writeObject(r);
            o.close();
            f.close();
            
            if(debugLog)
                logIntoFileIfExists("AudioDatabase: saveDatabase", "Database saved successfully");
        }catch (Exception e)
        {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioDatabase: saveDatabase", sw.toString());
            }
            System.out.println("Failed to create the \"database.dat\" file.");
        }
    }

    public static ObservableList<RecordedAudio> loadDatabase()
    {
        if(debugLog)
            logIntoFileIfExists("AudioDatabase: loadDatabase", "Loading database");
            
        ObservableList<RecordedAudio> database = FXCollections.observableArrayList();
        try
        {
            String fileSeparator = System.getProperty("file.separator");
            FileInputStream fi = new FileInputStream("res" + fileSeparator + "database.dat");
            ObjectInputStream oi = new ObjectInputStream(fi);
            Object object;
            while(true)
            {
                try{
                    object = oi.readObject();
                }
                catch(IOException e){
                    break;
                }
                if(object != null)
                    database.add((RecordedAudio) object);
            }

            oi.close();
            fi.close();
            
            if(debugLog)
                logIntoFileIfExists("AudioDatabase: loadDatabase", "Database loaded successfully, " + database.size() + " entries");
        }catch (Exception e)
        {
            if(debugLog)
            {
                StringWriter sw = new StringWriter();
                e.printStackTrace(new PrintWriter(sw));
                logIntoFileIfExists("AudioDatabase: loadDatabase", sw.toString());
            }
            System.out.println("Failed to read the \"database.dat\" file.");
        }
        return database;
    }
}
