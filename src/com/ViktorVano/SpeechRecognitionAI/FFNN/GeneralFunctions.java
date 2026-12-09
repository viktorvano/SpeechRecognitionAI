package com.ViktorVano.SpeechRecognitionAI.FFNN;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Locale;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class GeneralFunctions {
    public static void showVectorValues(String label, ArrayList<Float> v)
    {
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: showVectorValues", "Showing vector values for label: " + label);
        System.out.println(label + " ");
        for (int i = 0; i < v.size(); i++)
        {
            System.out.println(v.get(i) + " ");
        }
        System.out.println();
    }

    public static String formatFloatToString12(float number)
    {
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: formatFloatToString12", "Formatting float to 12 decimals: " + number);
        DecimalFormatSymbols formatSymbols = new DecimalFormatSymbols(Locale.getDefault());
        formatSymbols.setDecimalSeparator('.');
        String result = new DecimalFormat("##########.############", formatSymbols).format(number);
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: formatFloatToString12", "Formatted result: " + result);
        return result;
    }

    public static String formatFloatToString4(float number)
    {
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: formatFloatToString4", "Formatting float to 4 decimals: " + number);
        DecimalFormatSymbols formatSymbols = new DecimalFormatSymbols(Locale.getDefault());
        formatSymbols.setDecimalSeparator('.');
        String result = new DecimalFormat("##########.####", formatSymbols).format(number);
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: formatFloatToString4", "Formatted result: " + result);
        return result;
    }

    public static String colorStyle(float value)
    {
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: colorStyle", "Creating color style for value: " + value);
        if(value > 1.0f)
            value = 1.0f;
        else if(value < -1.0f)
            value = -1.0f;

        value *= 255.0f;
        boolean positive = true;
        if(value >= 0.0f)
        {
            positive=true;
        }else
        {
            positive = false;
            value = -value;
        }
        String hexString = Integer.toHexString((int)value);
        String colorString = "-fx-background-color: #";
        if (positive)
        {
            if (hexString.length()>1)
                colorString += "00" + hexString + "00";
            else
                colorString += "000" + hexString + "00";
        }else
        {
            if (hexString.length()>1)
                colorString += "0000" + hexString;
            else
                colorString += "00000" + hexString;
        }
        if(debugLog)
            logIntoFileIfExists("GeneralFunctions: colorStyle", "Color style created: " + colorString);

        return colorString;
    }
}
