package com.ViktorVano.SpeechRecognitionAI.FFNN;

import java.util.ArrayList;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class Layer extends ArrayList<Neuron> {

    public Layer()
    {
        super();
        if(debugLog)
            logIntoFileIfExists("Layer: constructor", "Creating layer");
    }

    @Override
    public boolean add(Neuron aNeuron) {
        return super.add(aNeuron);
    }

    public Neuron peekLast() {
        return super.get(this.size()-1);
    }

    @Override
    public void clear() {
        if(debugLog)
            logIntoFileIfExists("Layer: clear", "Clearing layer, current size: " + this.size());
        super.clear();
    }

    @Override
    public int size() {
        if(debugLog)
            logIntoFileIfExists("Layer: size", "Getting layer size: " + super.size());
        return super.size();
    }
}
