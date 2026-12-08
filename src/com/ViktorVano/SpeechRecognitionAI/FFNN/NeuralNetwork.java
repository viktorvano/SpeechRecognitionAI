package com.ViktorVano.SpeechRecognitionAI.FFNN;

import java.awt.*;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.stream.IntStream;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;
import static com.ViktorVano.SpeechRecognitionAI.FFNN.Weights.allocateNewWeights;

public class NeuralNetwork {

    public NeuralNetwork(ArrayList<Integer> topology)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: constructor", "Creating neural network with topology: " + topology);
        m_loss = 0;
        m_recentAverageLoss = 0;
        int numLayers = topology.size();
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: constructor", "Number of layers: " + numLayers);
        m_layers = new ArrayList<>();
        for (int layerNum = 0; layerNum < numLayers; layerNum++)
        {
            m_layers.add(new Layer());
            int numOutputs = layerNum == topology.size() - 1 ? 0 : topology.get(layerNum + 1);

            // We have made a new Layer, now fill it with neurons, and add a bias neuron to the layer.
            for (int neuronNum = 0; neuronNum <= topology.get(layerNum); neuronNum++)
            {
                m_layers.get(m_layers.size()-1).add(new Neuron(numOutputs, neuronNum));
                if(debugLog)
                    logIntoFileIfExists("NeuralNetwork: constructor", "Made a neuron: " + neuronNum);
            }

            // Force the bias node's output value to 1.0. It's last neuron created above
            m_layers.get(m_layers.size()-1).peekLast().setOutputValue(1.0f);
        }
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: constructor", "Neural network created successfully");
    }

    public void feedForward(ArrayList<Float> inputValues)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: feedForward", "Starting feed forward with " + inputValues.size() + " input values");
        assert(inputValues.size() == m_layers.get(0).size() - 1);

        // Assign (latch) the input values into the input neurons
        IntStream.range(0, inputValues.size()).parallel().
                forEach(i -> m_layers.get(0).get(i).setOutputValue(inputValues.get(i)));

        // Forward propagate
        for (int layerNum = 1; layerNum < m_layers.size(); layerNum++)
        {
            Layer prevLayer = m_layers.get(layerNum - 1);

            final int finalLayerNum = layerNum;
            IntStream.range(0, m_layers.get(layerNum).size() - 1).parallel().
                    forEach(n -> m_layers.get(finalLayerNum).get(n).feedForward(prevLayer));
        }
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: feedForward", "Feed forward completed");
    }

    public void backProp(ArrayList<Float> targetValues)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: backProp", "Starting backpropagation with " + targetValues.size() + " target values");
        // Calculate overall net loss (RMS of output neuron losses)
        Layer outputLayer = m_layers.get(m_layers.size()-1);
        m_loss = 0.0f;

        IntStream.range(0, outputLayer.size() - 1).parallel().forEach(n ->
        {
            float delta = targetValues.get(n) - outputLayer.get(n).getOutputValue();
            m_loss += delta * delta;
        });
        m_loss /= outputLayer.size() - 1; //get average loss squared
        m_loss = (float)Math.sqrt(m_loss); // RMS

        // Implement a recent average measurement;

        m_recentAverageLoss = m_loss;

        // Calculate output layer gradients
        IntStream.range(0, outputLayer.size() - 1).parallel().forEach(n ->
        {
            outputLayer.get(n).calcOutputGradients(targetValues.get(n));
        });

        // Calculate gradients on hidden layers
        for (int layerNum = m_layers.size() - 2; layerNum > 0; layerNum--)
        {
            Layer hiddenLayer = m_layers.get(layerNum);
            Layer nextLayer = m_layers.get(layerNum + 1);

            hiddenLayer.parallelStream().forEach(neuron -> neuron.calcHiddenGradients(nextLayer));
        }

        // For all layers from outputs to first hidden layer.
        // update connection weights

        for (int layerNum = m_layers.size() - 1; layerNum > 0; layerNum--)
        {
            Layer layer = m_layers.get(layerNum);
            Layer prevLayer = m_layers.get(layerNum - 1);

            IntStream.range(0, layer.size() - 1).parallel().forEach(n -> layer.get(n).updateInputWeights(prevLayer));
        }
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: backProp", "Backpropagation completed");
    }

    public void getResults(ArrayList<Float> resultValues)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: getResults", "Getting results with size: " + resultValues.size());
        resultValues.clear();

        for (int n = 0; n < m_layers.get(m_layers.size()-1).size() - 1; n++)
        {
            resultValues.add(m_layers.get(m_layers.size()-1).get(n).getOutputValue());
        }
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: getResults", "Results retrieved successfully");
    }

    public float getNeuronOutput(int layer, int neuron)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: getNeuronOutput", "Getting neuron output for layer " + layer + ", neuron " + neuron);
        return m_layers.get(layer).get(neuron).getOutputValue();
    }

    public float getRecentAverageLoss() { 
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: getRecentAverageLoss", "Getting recent average loss: " + m_recentAverageLoss);
        return m_recentAverageLoss; 
    }

    public void saveNeuronWeights()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: saveNeuronWeights", "Saving neuron weights");
        Toolkit.getDefaultToolkit().beep();
        System.out.println("Saving Neuron Weights...");
        savingWeightsPopUp = true;
        updateTrainingLabel = true;
        neuronIndex = 0;
        allocateNewWeights();
        // Forward propagate
        for (int layerNum = 1; layerNum < m_layers.size(); layerNum++)
        {
            if(debugLog)
                logIntoFileIfExists("NeuralNetwork: saveNeuronWeights", "Reading weights from Layer: " + layerNum);
            Layer prevLayer = m_layers.get(layerNum - 1);
            for (int n = 0; n < m_layers.get(layerNum).size() - 1; n++)
            {
                m_layers.get(layerNum).get(n).saveInputWeights(prevLayer);
            }
        }
        System.out.println("All Weights are Saved.");
        Toolkit.getDefaultToolkit().beep();
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: saveNeuronWeights", "Weights saved successfully");
    }

    public void loadNeuronWeights()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: loadNeuronWeights", "Loading neuron weights");
        System.out.println("Loading Weights...");
        loadingStep = 1;
        neuronIndex = 0;
        allocateNewWeights();

        System.out.println("Reading file weights.dat...");
        try
        {
            String fileSeparator = System.getProperty("file.separator");
            FileInputStream fi = new FileInputStream("res" + fileSeparator + "weights.dat");
            FileChannel fc = fi.getChannel();
            ByteBuffer buffer = ByteBuffer.allocate((int) fc.size());
            fc.read(buffer);
            buffer.flip();
            while(true)
            {
                if(buffer.hasRemaining())
                {
                    weights[neuronIndex++] = buffer.getFloat();
                }else
                    break;
            }

            fi.close();
        }catch (Exception e)
        {
            System.out.println("Failed to read the \"weights.dat\" file.");
        }
        int loadedWeights = neuronIndex;

        loadingStep = 2;
        if(neuronIndex == weights.length)
        {
            System.out.println("Weights loaded.");
        }else
        {
            System.out.println("Weights size did not match with the topology.");
            System.out.println("Loaded only what was there.");
            System.out.println("The rest are random weights.");
        }

        //Transfer Learning: Neural network will load as many neurons as it has in weights, rest are random weights.
        neuronIndex = 0;
        // Forward propagate
        for (int layerNum = 1; layerNum < m_layers.size(); layerNum++)
        {
            if(debugLog)
                logIntoFileIfExists("NeuralNetwork: loadNeuronWeights", "Loading Layer: " + layerNum);
            Layer prevLayer = m_layers.get(layerNum - 1);
            for (int n = 0; n < m_layers.get(layerNum).size() - 1; n++)
            {
                m_layers.get(layerNum).get(n).loadInputWeights(prevLayer, loadedWeights);
            }
        }

        Toolkit.getDefaultToolkit().beep();
        if(debugLog)
            logIntoFileIfExists("NeuralNetwork: loadNeuronWeights", "Weights loaded successfully");
    }

    private final ArrayList<Layer> m_layers; // m_layers[layerNum][neuronNum]
    private float m_loss;
    private float m_recentAverageLoss;
}
