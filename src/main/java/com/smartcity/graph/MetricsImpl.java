package com.smartcity.graph;

import java.util.HashMap;
import java.util.Map;

public class MetricsImpl implements Metrics {
    private Map<String, Long> counters = new HashMap<>();
    private long startTime;
    private long endTime;

    @Override
    public void incrementCounter(String name) {
        incrementCounter(name, 1);
    }

    @Override
    public void incrementCounter(String name, int amount) {
        counters.put(name, counters.getOrDefault(name, 0L) + amount);
    }

    @Override
    public long getCounter(String name) {
        return counters.getOrDefault(name, 0L);
    }

    @Override
    public void startTimer() {
        startTime = System.nanoTime();
    }

    @Override
    public void stopTimer() {
        endTime = System.nanoTime();
    }

    @Override
    public long getElapsedNanos() {
        return endTime - startTime;
    }

    @Override
    public double getElapsedMillis() {
        return getElapsedNanos() / 1_000_000.0;
    }

    @Override
    public void reset() {
        counters.clear();
        startTime = 0;
        endTime = 0;
    }

    @Override
    public String getReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Time: ").append(String.format("%.3f ms\n", getElapsedMillis()));
        for (Map.Entry<String, Long> entry : counters.entrySet()) {
            sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}