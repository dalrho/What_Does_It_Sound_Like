package org.example.whatdoesitsoundlike.data;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.util.Collections;
import java.util.List;

public class TelemetryDataProvider implements DataProvider {

    private final OperatingSystemMXBean osBean;
    private final List<String> columns = Collections.singletonList("CPU Load");
    
    // Store current sampled tick to prevent polling OS multiple times per identical tick across agents
    private double currentCpuLoad = 0.0;

    public TelemetryDataProvider() {
        this.osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
    }

    @Override
    public String getProviderName() {
        return "System Telemetry";
    }

    @Override
    public List<String> getAvailableColumns() {
        return columns;
    }

    @Override
    public Double getValue(String columnId) {
        if ("CPU Load".equals(columnId)) {
            return currentCpuLoad;
        }
        return 0.0;
    }

    @Override
    public void advanceTick() {
        // Poll OS exactly once per global beat
        double cpu = osBean.getCpuLoad();
        if (cpu >= 0) {
            currentCpuLoad = cpu;
        }
    }
}
