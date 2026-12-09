package com.ViktorVano.SpeechRecognitionAI.FFNN;

import com.ViktorVano.SpeechRecognitionAI.Audio.BufferWordMarker;
import com.ViktorVano.SpeechRecognitionAI.Audio.GeneratedAudio;
import com.ViktorVano.SpeechRecognitionAI.Audio.RecordedAudio;
import com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Classifier;
import com.ViktorVano.SpeechRecognitionAI.Tables.Orchestrator.OrchestratorWorker;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.XYChart;

import java.text.DecimalFormat;
import java.util.ArrayList;

import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.General.*;
import static com.ViktorVano.SpeechRecognitionAI.Miscellaneous.Parameters.*;

public class NeuralNetworkThread extends Thread {
    private final NeuralNetwork neuralNetwork;
    private ObservableList<RecordedAudio> records;
    private ObservableList<OrchestratorWorker> orchestratorWorkers;
    private ArrayList<GeneratedAudio> generatedRecords;
    private final ArrayList<Float> generatedTargetOutputs = new ArrayList<>();
    private final ArrayList<Classifier> classifierOutputs;
    private boolean runThread;
    private String recognizedMessage;
    private boolean showOneTimeOutput;
    private OrchestratorWorker recognizedOrchestratorWorker;
    private ArrayList<BufferWordMarker> bufferWordMarkers = new ArrayList();
    private int workerWordIndex = -1;

    public NeuralNetworkThread(ArrayList<Classifier> classifier)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: constructor", "Creating neural network thread");
        this.neuralNetwork = new NeuralNetwork(topology);
        LoadWeights loadWeights = new LoadWeights();
        loadWeights.start();
        this.records = FXCollections.observableArrayList();
        this.classifierOutputs = classifier;
        this.runThread = false;
        this.showOneTimeOutput = false;
        this.recognizedMessage = "";
        if(input == null)
            input = new ArrayList<>();
        else
            input.clear();
        if(result == null)
            result = new ArrayList<>();
        else
            result.clear();
        inputNodes = topology.get(0);
        outputNodes = topology.get(topology.size() - 1);
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: constructor", "Neural network thread created successfully");
    }

    public boolean isFinished()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: isFinished", "Checking if thread is finished: " + !runThread);
        return !runThread;
    }

    public void startAnalysis()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: startAnalysis", "Starting analysis");
        runThread = true;
    }

    public String getRecognizedMessage()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: getRecognizedMessage", "Getting recognized message: " + recognizedMessage);
        return recognizedMessage;
    }

    public void setRecords(ObservableList<RecordedAudio> recordedWords)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: setRecords", "Setting records with size: " + recordedWords.size());
        this.records = recordedWords;
    }

    public void setOrchestratorWorkers(ObservableList<OrchestratorWorker> orchestratorWorkers, ArrayList<BufferWordMarker> bufferWordMarkers)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: setOrchestratorWorkers", "Setting orchestrator workers with size: " + orchestratorWorkers.size());
        this.bufferWordMarkers = bufferWordMarkers;
        this.orchestratorWorkers = orchestratorWorkers;
        this.recognizedOrchestratorWorker = null;
        this.workerWordIndex = -1;
    }

    public OrchestratorWorker getRecognizedOrchestratorWorker()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: getRecognizedOrchestratorWorker", "Getting recognized orchestrator worker");
        return this.recognizedOrchestratorWorker;
    }

    public int getWorkerWordIndex()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: getWorkerWordIndex", "Getting worker word index: " + this.workerWordIndex);
        return this.workerWordIndex;
    }

    public BufferWordMarker getBufferWordMarker()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: getBufferWordMarker", "Getting buffer word marker for index: " + this.workerWordIndex);
        if(this.workerWordIndex != -1)
            return bufferWordMarkers.get(this.workerWordIndex);
        else
            return null;
    }

    public void analyzeWord(RecordedAudio word)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: analyzeWord", "Analyzing word");
        if(generatedRecords != null && !generatedRecords.isEmpty())
        {
            generatedRecords.clear();
        }
        ObservableList<RecordedAudio> recordedWords = FXCollections.observableArrayList();
        recordedWords.add(word);
        this.records = recordedWords;
        showOneTimeOutput = true;
        if(this.getState() == Thread.State.NEW)
        {
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: analyzeWord", "Starting new thread");
            this.start();
        }
        this.startAnalysis();
    }

    public void setGeneratedAudioRecords(ArrayList<GeneratedAudio> generatedWords)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: setGeneratedAudioRecords", "Setting generated audio records with size: " + generatedWords.size());
        this.generatedTargetOutputs.clear();
        int targetIndex = generatedWords.get(0).wordIndex;
        for(int i=0; i<outputNodes; i++)
        {
            if(i == targetIndex)
                this.generatedTargetOutputs.add(1.0f);
            else
                this.generatedTargetOutputs.add(0.0f);
        }
        this.generatedRecords = generatedWords;
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: setGeneratedAudioRecords", "Generated words are set...");
    }

    public ArrayList<GeneratedAudio> getGeneratedRecords()
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: getGeneratedRecords", "Getting generated records with size: " + this.generatedRecords.size());
        return this.generatedRecords;
    }

    private float calculateGeneratedOutputLoss(ArrayList<Float> result, ArrayList<Float> generatedTargetOutputs)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: calculateGeneratedOutputLoss", "Calculating output loss for " + result.size() + " results");
        if (result.size() != generatedTargetOutputs.size()) {
            throw new IllegalArgumentException("Output and target size must match");
        }

        float sumSquaredError = 0f;

        for (int i = 0; i < result.size(); i++) {
            float diff = result.get(i) - generatedTargetOutputs.get(i);
            sumSquaredError += diff * diff;
        }

        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: calculateGeneratedOutputLoss", "Calculated loss: " + (sumSquaredError / result.size()));
        return sumSquaredError / result.size(); // Mean Squared Error
    }

    private int findMaximumValueIndex(ArrayList<Float> values)
    {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: findMaximumValueIndex", "Finding maximum value index in array of size: " + values.size());
        int maximumIndex = 0;
        for(int i=0; i<values.size(); i++)
        {
            if(values.get(i) > values.get(maximumIndex))
                maximumIndex = i;
        }
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: findMaximumValueIndex", "Found maximum index: " + maximumIndex);
        return maximumIndex;
    }

    @Override
    public void run() {
        if(debugLog)
            logIntoFileIfExists("NeuralNetworkThread: run", "Starting neural network thread");
        super.run();
        while(true)
        {
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: run", "Neural Network Thread is waiting.");
            while (!runThread){
                try {
                    this.sleep(50);
                }catch (Exception e)
                {
                    if(debugLog)
                        logIntoFileIfExists("NeuralNetworkThread: run", "Neural Network Thread sleep went wrong.");
                }
            }
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: run", "Speech being processed.");
            recognizedMessage = "";
            boolean scoreGeneratedAudio = false;
            int generatedWordIndex = 0;
            int workerWordIndex = 0;
            if(generatedRecords != null && !generatedRecords.isEmpty())
            {
                if(!records.isEmpty())
                {
                    records.clear();
                }
                for(GeneratedAudio generatedAudio : generatedRecords)
                {
                    records.add(generatedAudio.recordedAudio);
                }
                scoreGeneratedAudio = true;
                if(debugLog)
                    logIntoFileIfExists("NeuralNetworkThread: run", "Generated words are going to be scored...");
            }

            while (!records.isEmpty())
            {
                input.clear();
                normalizeInputs(input, records.get(0));
                neuralNetwork.feedForward(input);
                neuralNetwork.getResults(result);
                int maximumIndex = findMaximumValueIndex(result);
                if(!result.isEmpty() && !scoreGeneratedAudio)
                {
                    if (result.get(maximumIndex) > classifierThreshold)
                    {
                        if(entityRole.equalsIgnoreCase("Worker"))
                        {
                            if(debugLog)
                                logIntoFileIfExists("NeuralNetworkThread: run", "Word \"" + classifierOutputs.get(maximumIndex).getName() + "\" has " + (result.get(maximumIndex) * 100.0f) + "% match.");
                            if (recognizedMessage.length() == 0)
                                recognizedMessage = classifierOutputs.get(maximumIndex).getName();
                            else if (classifierOutputs.get(maximumIndex).getName().length() > 0)//skips in case of an empty string ""
                                recognizedMessage += " " + classifierOutputs.get(maximumIndex).getName();
                        }else
                        { // Orchestrator
                            String recognizedWord = classifierOutputs.get(maximumIndex).getName();
                            for (OrchestratorWorker worker : orchestratorWorkers)
                            {
                                if(recognizedWord.equals(worker.name))
                                {
                                    this.recognizedOrchestratorWorker = worker;
                                    recognizedMessage = "Recognized Worker: " + worker.name;
                                    this.workerWordIndex = workerWordIndex;
                                    break;
                                }
                            }
                            workerWordIndex++;
                        }
                    } else
                    {
                        if(debugLog)
                            logIntoFileIfExists("NeuralNetworkThread: run", "Word \"" + classifierOutputs.get(maximumIndex).getName() + "\" has low  match " + (result.get(maximumIndex) * 100.0f) + "%.");
                    }

                    if (printNetworkValues)
                    {
                        //From the fist hidden layer to the output layer. Input layer contains just a normalized data.
                        for (int layer = 1; layer < topology.size(); layer++)
                        {
                            if(debugLog)
                                logIntoFileIfExists("NeuralNetworkThread: run", "Layer " + layer);
                            for (int neuron = 0; neuron < topology.get(layer); neuron++)
                                if(debugLog)
                                    logIntoFileIfExists("NeuralNetworkThread: run", "Neuron " + neuron + ": " + neuralNetwork.getNeuronOutput(layer, neuron));
                        }
                        if(debugLog)
                            logIntoFileIfExists("NeuralNetworkThread: run", "New line after printing the last layer");
                    }

                    if (plotNeuralCharts)
                    {
                        for (int layer = 1; layer < topology.size(); layer++)
                        {
                            neuralChartSeries.add(new XYChart.Series<>());
                            for (int neuron = 0; neuron < topology.get(layer); neuron++)
                                neuralChartSeries.get(layer).getData().add(new XYChart.Data<>(neuron + 1, neuralNetwork.getNeuronOutput(layer, neuron)));
                        }
                        chartClassifierName = classifierOutputs.get(maximumIndex).getName();
                        DecimalFormat df = new DecimalFormat("##.##");
                        chartClassifierMatch = df.format(result.get(maximumIndex) * 100.0) + "%";
                        displayNeuralChart = true;
                    }

                    if (showOneTimeOutput)
                    {
                        showOneTimeOutput = false;
                        int layer = topology.size()-1;
                        neuralChartSeries.clear();
                        neuralChartSeries.add(new XYChart.Series<>());
                        for (int neuron = 0; neuron < topology.get(layer); neuron++)
                            neuralChartSeries.get(0).getData().add(new XYChart.Data<>(neuron + 1, neuralNetwork.getNeuronOutput(layer, neuron)));

                        chartClassifierName = classifierOutputs.get(maximumIndex).getName();
                        DecimalFormat df = new DecimalFormat("##.##");
                        chartClassifierMatch = df.format(result.get(maximumIndex) * 100.0) + "%";
                        displayNeuralChart = true;
                    }

                    if (showFFT)
                    {
                        chartClassifierName = classifierOutputs.get(maximumIndex).getName();
                        DecimalFormat df = new DecimalFormat("##.##");
                        chartClassifierMatch = df.format(result.get(maximumIndex) * 100.0) + "%";
                        displayFFTChart = true;
                    }
                }else if(scoreGeneratedAudio)
                {
                    try{
                        generatedRecords.get(generatedWordIndex).loss = calculateGeneratedOutputLoss(result, generatedTargetOutputs);
                    }catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
                generatedWordIndex++;
                records.remove(0);
                if(entityRole.equalsIgnoreCase("Orchestrator")
                && this.recognizedOrchestratorWorker != null)
                {
                    records.clear();
                }
            }
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: run", "Speech analysed.");
            runThread = false;
        }
    }

    class LoadWeights extends Thread {
        public LoadWeights(){
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: LoadWeights", "Creating LoadWeights thread");
        }

        @Override
        public void run() {
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: LoadWeights.run", "Loading neuron weights");
            super.run();
            neuralNetwork.loadNeuronWeights();
            weightsLoaded = true;
            if(debugLog)
                logIntoFileIfExists("NeuralNetworkThread: LoadWeights.run", "Weights loaded successfully");
        }
    }
}
