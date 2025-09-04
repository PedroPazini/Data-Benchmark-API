package com.br.benchmark.data.metrics;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.DoubleAdder;

public class StrategyMetrics {
    private final DoubleAdder totalDurationS = new DoubleAdder();
    private final AtomicLong totalRecords = new AtomicLong(0);
    private final AtomicLong runs = new AtomicLong(0);
    private final Set<String> activeThreads = ConcurrentHashMap.newKeySet();

    public void record(int count, double durationS, String threadName) {
        totalRecords.addAndGet(count);
        totalDurationS.add(durationS);
        runs.incrementAndGet();
        if (threadName != null) activeThreads.add(threadName);
    }

    public double getAverageTimeS() {
        return runs.get() == 0 ? 0 : totalDurationS.doubleValue() / runs.get();

    }

    public double getAverageThroughput() {
        return runs.get() == 0 ? 0 : (double) totalRecords.get() / totalDurationS.doubleValue();
    }

    public int getThreadsUsed() {
        return activeThreads.size();
    }

    public void addActiveThread(String threadName){
        activeThreads.add(threadName);
    }

    public long getTotalRuns(){
        return runs.get();
    }

    public void resetActiveThreads() { activeThreads.clear(); }
}

