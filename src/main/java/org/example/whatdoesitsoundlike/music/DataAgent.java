package org.example.whatdoesitsoundlike.music;

import org.example.whatdoesitsoundlike.data.DataProvider;

public class DataAgent {
    private final String name;
    private final DataProvider dataProvider;
    private final String columnId;
    private final int midiChannel;
    private final int patchNumber;

    public DataAgent(String name, DataProvider dataProvider, String columnId, int midiChannel, int patchNumber) {
        this.name = name;
        this.dataProvider = dataProvider;
        this.columnId = columnId;
        this.midiChannel = midiChannel;
        this.patchNumber = patchNumber;
    }

    public DataProvider getDataProvider() {
        return dataProvider;
    }

    public String getColumnId() {
        return columnId;
    }

    public int getMidiChannel() {
        return midiChannel;
    }
    
    public int getPatchNumber() {
        return patchNumber;
    }
    
    public String getName() {
        return name;
    }

    // Fetches the current data value normalized ideally [0.0, 1.0]
    public double getCurrentValue() {
        return dataProvider.getValue(columnId);
    }
}
