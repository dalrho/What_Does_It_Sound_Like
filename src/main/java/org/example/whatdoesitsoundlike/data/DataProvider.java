package org.example.whatdoesitsoundlike.data;

import java.util.List;

public interface DataProvider {
    /**
     * Get the name of this data source
     */
    String getProviderName();

    /**
     * Get available columns to map
     */
    List<String> getAvailableColumns();

    /**
     * Get the current value of a mapped column, normalized between 0.0 and 1.0 ideally.
     */
    Double getValue(String columnId);

    /**
     * Advance the internal clock for static data (e.g. move to next row in CSV).
     * For real-time metrics, this might be a no-op.
     */
    void advanceTick();
}
