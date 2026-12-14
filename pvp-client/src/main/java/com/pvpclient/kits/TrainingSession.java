package com.pvpclient.kits;

import java.util.ArrayList;
import java.util.List;

/**
 * Practice-scenario tracker: timing, accuracy, consistency, successful
 * interactions, mistakes and session performance per scenario.
 */
public class TrainingSession {
    private String scenario;
    private long startedMs;
    private long endedMs;
    private int attempts;
    private int successes;
    private int mistakes;
    private final List<Long> timingsMs = new ArrayList<>();

    public TrainingSession(String scenario) {
        this.scenario = scenario;
        this.startedMs = System.currentTimeMillis();
    }

    public void recordAttempt(long timingMs, boolean success) {
        attempts++;
        timingsMs.add(timingMs);
        if (success) {
            successes++;
        } else {
            mistakes++;
        }
    }

    public void finish() {
        endedMs = System.currentTimeMillis();
    }

    public String getScenario() {
        return scenario;
    }

    public long getStartedMs() {
        return startedMs;
    }

    public long getEndedMs() {
        return endedMs;
    }

    public int getAttempts() {
        return attempts;
    }

    public int getSuccesses() {
        return successes;
    }

    public int getMistakes() {
        return mistakes;
    }

    public double getAccuracy() {
        return attempts == 0 ? 0.0 : (double) successes / attempts;
    }

    public double getAverageTimingMs() {
        if (timingsMs.isEmpty()) {
            return 0.0;
        }
        return timingsMs.stream().mapToLong(Long::longValue).average().orElse(0.0);
    }

    public double getConsistency() {
        if (timingsMs.size() < 2) {
            return 1.0;
        }
        double average = getAverageTimingMs();
        double variance = timingsMs.stream()
                .mapToDouble(timing -> (timing - average) * (timing - average))
                .average().orElse(0.0);
        double stdDev = Math.sqrt(variance);
        return average == 0.0 ? 1.0 : Math.max(0.0, 1.0 - stdDev / average);
    }

    public String summary() {
        return String.format("%s: %d/%d (%.0f%%) avg %.0fms consistency %.0f%%",
                scenario, successes, attempts, getAccuracy() * 100.0, getAverageTimingMs(), getConsistency() * 100.0);
    }
}
