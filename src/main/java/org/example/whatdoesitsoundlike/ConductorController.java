package org.example.whatdoesitsoundlike;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import org.example.whatdoesitsoundlike.audio.AudioSynthesizer;
import org.example.whatdoesitsoundlike.data.CsvDataProvider;
import org.example.whatdoesitsoundlike.data.DataProvider;
import org.example.whatdoesitsoundlike.data.TelemetryDataProvider;
import org.example.whatdoesitsoundlike.music.DataAgent;
import org.example.whatdoesitsoundlike.music.GlobalHarmonicController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConductorController {

    @FXML private Label statusLabel;
    @FXML private Canvas visualizerCanvas;
    
    @FXML private ComboBox<String> scaleComboBox;
    @FXML private ComboBox<String> bpmComboBox;

    @FXML private ComboBox<String> agent1Source;
    @FXML private ComboBox<String> agent1Patch;
    @FXML private ComboBox<String> agent2Source;
    @FXML private ComboBox<String> agent2Patch;
    @FXML private ComboBox<String> agent3Source;
    @FXML private ComboBox<String> agent3Patch;

    private AudioSynthesizer audioSynthesizer;
    private GlobalHarmonicController harmonicController;
    private AnimationTimer visualizerTimer;

    // Data Management
    private DataProvider telemetryProvider;
    private DataProvider csvProvider;
    private final Map<String, DataProvider> sourceMap = new HashMap<>();

    // Instruments patch map
    private final Map<String, Integer> instrumentMap = new HashMap<>();

    @FXML
    public void initialize() {
        // Init engines
        audioSynthesizer = new AudioSynthesizer();
        harmonicController = new GlobalHarmonicController(audioSynthesizer);

        // Load Data Providers
        telemetryProvider = new TelemetryDataProvider();
        csvProvider = new CsvDataProvider("sample_data.csv", "Sample CSV");

        // Prepare source drop-downs
        List<String> allSources = new ArrayList<>();
        allSources.add("Off");
        for (String col : telemetryProvider.getAvailableColumns()) {
            String id = "Telemetry: " + col;
            allSources.add(id);
            sourceMap.put(id, telemetryProvider);
        }
        for (String col : csvProvider.getAvailableColumns()) {
            String id = "CSV: " + col;
            allSources.add(id);
            sourceMap.put(id, csvProvider);
        }

        // Prepare Instruments drop-downs
        instrumentMap.put("Piano", 0);
        instrumentMap.put("Electric Piano", 4);
        instrumentMap.put("Marimba", 12);
        instrumentMap.put("Synth Bass", 38);
        instrumentMap.put("Violin", 40);
        instrumentMap.put("Cello", 42);
        instrumentMap.put("Flute", 73);
        
        List<String> instruments = new ArrayList<>(instrumentMap.keySet());

        ComboBox<String>[] sources = new ComboBox[]{agent1Source, agent2Source, agent3Source};
        ComboBox<String>[] patches = new ComboBox[]{agent1Patch, agent2Patch, agent3Patch};

        for (int i = 0; i < 3; i++) {
            sources[i].getItems().addAll(allSources);
            sources[i].setValue("Off");
            sources[i].setOnAction(e -> rebuildAgents());

            patches[i].getItems().addAll(instruments);
            patches[i].setValue("Piano");
            patches[i].setOnAction(e -> rebuildAgents());
        }

        // Global Constraints
        scaleComboBox.getItems().addAll("A Minor Pentatonic", "C Major Pentatonic");
        scaleComboBox.setValue("A Minor Pentatonic");
        scaleComboBox.setOnAction(e -> harmonicController.setScale(scaleComboBox.getValue()));

        bpmComboBox.getItems().addAll("60 BPM (Slow)", "120 BPM (Normal)", "240 BPM (Fast)", "480 BPM (Presto)");
        bpmComboBox.setValue("120 BPM (Normal)");
        bpmComboBox.setOnAction(e -> {
            int bpm = Integer.parseInt(bpmComboBox.getValue().split(" ")[0]);
            harmonicController.setBpm(bpm);
        });

        // Binding Harmonic tick update to visualizer draw
        harmonicController.setOnTickUiUpdate(() -> Platform.runLater(this::drawVisualizer));

        harmonicController.start();
        rebuildAgents();
        statusLabel.setText("Status: Conducting Orchestra");
    }

    private void rebuildAgents() {
        harmonicController.clearAgents();
        
        ComboBox<String>[] sources = new ComboBox[]{agent1Source, agent2Source, agent3Source};
        ComboBox<String>[] patches = new ComboBox[]{agent1Patch, agent2Patch, agent3Patch};

        for (int i = 0; i < 3; i++) {
            String srcName = sources[i].getValue();
            if (srcName != null && !srcName.equals("Off")) {
                DataProvider provider = sourceMap.get(srcName);
                String col = srcName.split(": ")[1];
                Integer patch = instrumentMap.get(patches[i].getValue());
                if (patch == null) patch = 0;

                // Create agent and register to global harmonic controller
                // MIDI channels are 0-15. Let's assign channels 0, 1, 2 to the agents.
                DataAgent agent = new DataAgent("Agent " + (i+1), provider, col, i, patch);
                harmonicController.addAgent(agent);
            }
        }
    }

    private void drawVisualizer() {
        GraphicsContext gc = visualizerCanvas.getGraphicsContext2D();
        double width = visualizerCanvas.getWidth();
        double height = visualizerCanvas.getHeight();

        // Fade effect to simulate trails
        gc.setFill(new Color(0.07, 0.07, 0.07, 0.3));
        gc.fillRect(0, 0, width, height);

        List<DataAgent> activeAgents = harmonicController.getAgents();
        if (activeAgents.isEmpty()) return;

        double sectionWidth = width / activeAgents.size();

        for (int i = 0; i < activeAgents.size(); i++) {
            DataAgent agent = activeAgents.get(i);
            double val = agent.getCurrentValue();
            
            double xBase = i * sectionWidth + (sectionWidth / 2.0);
            double circleRadius = 10 + (val * 80); // Size reacts to value
            double yPos = height - (val * height); // High value = top of canvas
            
            // Colors per agent
            Color c = Color.CYAN;
            if (i == 1) c = Color.MAGENTA;
            if (i == 2) c = Color.SPRINGGREEN;
            
            gc.setFill(c);
            gc.fillOval(xBase - circleRadius/2, yPos - circleRadius/2, circleRadius, circleRadius);
            
            // Label
            gc.setFill(Color.WHITE);
            gc.fillText(agent.getName() + ": " + String.format("%.2f", val), xBase - 30, yPos + circleRadius + 10);
        }
    }

    public void shutdown() {
        if (harmonicController != null) {
            harmonicController.stop();
        }
        if (audioSynthesizer != null) {
            audioSynthesizer.close();
        }
    }
}
