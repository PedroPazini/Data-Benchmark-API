package com.br.benchmark.data.service.impl;

import com.br.benchmark.data.metrics.UserMetrics;
import com.br.benchmark.data.service.BenchmarkService;
import com.br.benchmark.data.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BenchmarkServiceImpl implements BenchmarkService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMetrics userMetrics;

    @Override
    public void runBenchmarks() {
        Runnable[] strategies = new Runnable[] {
                this::benchmarkSequentially,
                this::benchmarkBatches,
                this::benchmarkAsyncConcurrent
        };

        int randomIndex = (int) (Math.random() * strategies.length);
        Runnable strategy = strategies[randomIndex];

        strategy.run();
    }

    private void benchmarkSequentially(){
        long startTime = System.currentTimeMillis();

        int size = userService.saveAllSequentially();

        long durationMs = System.currentTimeMillis() - startTime;
        double durationSec = durationMs / 1000.0;

        userMetrics.recordProcessed("sequential", size, durationSec, Thread.currentThread().getName());
    }

    private void benchmarkBatches(){
        long startTime = System.currentTimeMillis();

        int size = userService.saveAllInBatchesOf200();

        long durationMs = System.currentTimeMillis() - startTime;
        double durationSec = durationMs / 1000.0;

        userMetrics.recordProcessed("batch", size, durationSec, Thread.currentThread().getName());
    }

    private void benchmarkAsyncConcurrent(){
        userMetrics.resetThreads("async_concurrent");
        long startTime = System.currentTimeMillis();

        userService.saveAllAsyncConcurrent()
                .thenAccept(savedUsers -> {
                    long durationMs = System.currentTimeMillis() - startTime;
                    double durationSec = durationMs / 1000.0;
                    userMetrics.recordProcessed("async_concurrent", savedUsers.size(), durationSec, Thread.currentThread().getName());
                });
    }
}
