package com.ViktorVano.SpeechRecognitionAI.FFNN;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class FileManagement {
    public static String[] readFile(String filename)
    {
        if(debugLog)
            logIntoFileIfExists("FileManagement: readFile", "Reading file: " + filename);
        File file = new File(filename);

        try
        {
            //Create the file
            if (file.canRead() && file.exists())
            {
                System.out.println("File can be read!");
                if(debugLog)
                    logIntoFileIfExists("FileManagement: readFile", "File can be read!");
            } else {
                System.out.println("File does not exist.");
                if(debugLog)
                    logIntoFileIfExists("FileManagement: readFile", "File does not exist.");
            }

            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String[] data= new String[2];
            data[0] = reader.readLine();
            data[1] = reader.readLine();
            reader.close();
            System.out.println("Reading successful.");
            if(debugLog)
                logIntoFileIfExists("FileManagement: readFile", "Reading successful.");
            return data;
        }
        catch (Exception e)
        {
            if(debugLog)
                logIntoFileIfExists("FileManagement: readFile", "Exception occurred trying to read '" + filename + "'");
            System.err.format("Exception occurred trying to read '%s'.\n", filename);
            return null;
        }
    }

    public static ArrayList<String> readOrCreateFile(String filename)
    {
        if(debugLog)
            logIntoFileIfExists("FileManagement: readOrCreateFile", "Reading or creating file: " + filename);
        File file = new File(filename);

        try
        {
            //Create the file
            if (file.createNewFile())
            {
                System.out.println("File is created!");
                if(debugLog)
                    logIntoFileIfExists("FileManagement: readOrCreateFile", "File is created!");
            } else {
                System.out.println("File already exists.");
                if(debugLog)
                    logIntoFileIfExists("FileManagement: readOrCreateFile", "File already exists.");
            }

            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            ArrayList<String> fileContent = new ArrayList<>();
            do {
                line = reader.readLine();
                if(line!=null)
                {
                    fileContent.add(line);
                }
            }while (line!=null);
            reader.close();
            System.out.println("Reading successful.");
            if(debugLog)
                logIntoFileIfExists("FileManagement: readOrCreateFile", "Reading successful.");


            return fileContent;
        }
        catch (Exception e)
        {
            if(debugLog)
                logIntoFileIfExists("FileManagement: readOrCreateFile", "Exception occurred trying to read '" + filename + "'");
            System.err.format("Exception occurred trying to read '%s'.", filename);
            e.printStackTrace();
            return null;
        }
    }

    public static boolean writeToFile(String filename, String data)
    {
        if(debugLog)
            logIntoFileIfExists("FileManagement: writeToFile", "Writing to file: " + filename);
        File file = new File(filename);

        try
        {
            //Create the file
            if (file.createNewFile())
            {
                System.out.println("File is created!");
                if(debugLog)
                    logIntoFileIfExists("FileManagement: writeToFile", "File is created!");
            } else {
                System.out.println("File already exists.");
                if(debugLog)
                    logIntoFileIfExists("FileManagement: writeToFile", "File already exists.");
            }

            //Write Content
            FileWriter writer = new FileWriter(file);
            writer.write(data);
            writer.close();
            System.out.println("File write successful.");
            if(debugLog)
                logIntoFileIfExists("FileManagement: writeToFile", "File write successful.");
            return true;
        }
        catch (Exception e)
        {
            if(debugLog)
                logIntoFileIfExists("FileManagement: writeToFile", "Exception occurred trying to read '" + filename + "'");
            System.err.format("Exception occurred trying to read '%s'.", filename);
            e.printStackTrace();
            return false;
        }
    }
}

