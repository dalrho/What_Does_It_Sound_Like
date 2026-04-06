package org.example.whatdoesitsoundlike.data;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class CsvDataProvider implements DataProvider {

    private final String name;
    private final List<String> columns = new ArrayList<>();
    private final List<Map<String, Double>> rows = new ArrayList<>();
    private int currentIndex = 0;

    public CsvDataProvider(String filePath, String name) {
        this.name = name;
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> allRows = reader.readAll();
            if (allRows.isEmpty()) return;

            // First row is headers
            String[] headers = allRows.get(0);
            columns.addAll(Arrays.asList(headers));

            // Following rows are data
            for (int i = 1; i < allRows.size(); i++) {
                String[] rowData = allRows.get(i);
                Map<String, Double> rowMap = new HashMap<>();
                for (int j = 0; j < headers.length; j++) {
                    if (j < rowData.length) {
                        try {
                            double val = Double.parseDouble(rowData[j]);
                            rowMap.put(headers[j], val);
                        } catch (NumberFormatException ignored) {}
                    }
                }
                rows.add(rowMap);
            }
        } catch (IOException | CsvException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getProviderName() {
        return name;
    }

    @Override
    public List<String> getAvailableColumns() {
        return columns;
    }

    @Override
    public Double getValue(String columnId) {
        if (rows.isEmpty()) return 0.0;
        return rows.get(currentIndex).getOrDefault(columnId, 0.0);
    }

    @Override
    public void advanceTick() {
        if (!rows.isEmpty()) {
            currentIndex = (currentIndex + 1) % rows.size();
        }
    }
}
