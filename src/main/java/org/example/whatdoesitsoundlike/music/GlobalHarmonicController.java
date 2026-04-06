package org.example.whatdoesitsoundlike.music;

import org.example.whatdoesitsoundlike.audio.AudioSynthesizer;
import org.example.whatdoesitsoundlike.data.DataProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GlobalHarmonicController {

    private final AudioSynthesizer audioSynthesizer;
    private final List<DataAgent> agents = new ArrayList<>();
    private final List<DataProvider> providers = new ArrayList<>();
    private ScheduledExecutorService scheduler;
    
    private final Random random = new Random();

    // Scales
    private final int[] aMinorPentatonic = { 57, 60, 62, 64, 67, 69, 72, 74, 76, 79, 81, 84 };
    private final int[] cMajorPentatonic = { 60, 62, 64, 67, 69, 72, 74, 76, 79, 81, 84, 86 };
    private int[] currentScale = aMinorPentatonic;
    
    private int bpm = 120;
    
    // Callback to UI
    private Runnable onTickUiUpdate;

    public GlobalHarmonicController(AudioSynthesizer audioSynthesizer) {
        this.audioSynthesizer = audioSynthesizer;
    }

    public void setScale(String scaleName) {
        if ("C Major Pentatonic".equalsIgnoreCase(scaleName)) {
            currentScale = cMajorPentatonic;
        } else {
            currentScale = aMinorPentatonic;
        }
    }

    public void setBpm(int bpm) {
        this.bpm = bpm;
        if (scheduler != null && !scheduler.isShutdown()) {
            stop();
            start();
        }
    }

    public void registerProvider(DataProvider provider) {
        if (!providers.contains(provider)) {
            providers.add(provider);
        }
    }

    public void addAgent(DataAgent agent) {
        agents.add(agent);
        registerProvider(agent.getDataProvider());
        audioSynthesizer.setPatch(agent.getMidiChannel(), agent.getPatchNumber());
    }
    
    public void clearAgents() {
        agents.clear();
        providers.clear();
    }

    public List<DataAgent> getAgents() {
        return agents;
    }

    public void setOnTickUiUpdate(Runnable onTickUiUpdate) {
        this.onTickUiUpdate = onTickUiUpdate;
    }

    public void start() {
        if (scheduler != null && !scheduler.isShutdown()) return;
        
        // 60,000 ms per minute. 60000 / BPM = ms per beat. 
        // Let's tick twice per beat (8th notes).
        long intervalMs = (60000 / Math.max(1, bpm)) / 2;
        
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::tick, 0, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            scheduler = null;
        }
    }

    private void tick() {
        // 1. Advance all data providers exactly once
        for (DataProvider p : providers) {
            p.advanceTick();
        }

        // 2. Compute notes for each agent
        for (DataAgent agent : agents) {
            double value = agent.getCurrentValue();
            value = Math.max(0.0, Math.min(1.0, value)); // clamp just in case

            // Map value to scale index
            int baseIndex = (int) (value * (currentScale.length - 1));
            int jitter = random.nextInt(3) - 1; // -1, 0, +1
            int finalIndex = Math.max(0, Math.min(currentScale.length - 1, baseIndex + jitter));

            int pitch = currentScale[finalIndex];
            int velocity = 60 + (int) (value * 60);

            // Duration ms: let's base it on high load = short, low load = long
            int durationMs = 150 + (int) ((1.0 - value) * 400);

            audioSynthesizer.playNote(agent.getMidiChannel(), pitch, velocity, durationMs);
        }
        
        if (onTickUiUpdate != null) {
            onTickUiUpdate.run();
        }
    }
}
