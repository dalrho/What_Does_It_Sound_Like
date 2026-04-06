package org.example.whatdoesitsoundlike.audio;

import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Synthesizer;

public class AudioSynthesizer {
    private Synthesizer synthesizer;
    private MidiChannel[] channels;

    public AudioSynthesizer() {
        try {
            synthesizer = MidiSystem.getSynthesizer();
            synthesizer.open();
            channels = synthesizer.getChannels();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to initialize Audio Synthesizer: " + e.getMessage());
        }
    }

    public void playNote(int channelIndex, int pitch, int velocity, int durationMs) {
        if (channels != null && channels.length > channelIndex && channelIndex >= 0) {
            MidiChannel channel = channels[channelIndex];
            channel.noteOn(pitch, velocity);

            // Note off
            new Thread(() -> {
                try {
                    Thread.sleep(durationMs);
                    channel.noteOff(pitch, velocity);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    public void setPatch(int channelIndex, int patchNumber) {
        if (channels != null && channels.length > channelIndex && channelIndex >= 0) {
            channels[channelIndex].programChange(patchNumber); // Change instrument
        }
    }

    public void close() {
        if (synthesizer != null && synthesizer.isOpen()) {
            synthesizer.close();
        }
    }
}
