package com.smartcity.graph;


public interface Metrics {
    void incrementCounter(String name);
    void incrementCounter(String name, int amount);
    long getCounter(String name);
    void startTimer();
    void stopTimer();
    long getElapsedNanos();
    double getElapsedMillis();
    void reset();
    String getReport();
}
