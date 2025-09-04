package com.br.benchmark.data.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserMetrics {

    private final Map<String, StrategyMetrics> strategies = new ConcurrentHashMap<>();

    public UserMetrics(MeterRegistry registry) {
        strategies.put("sequential", new StrategyMetrics());
        strategies.put("batch", new StrategyMetrics());
        strategies.put("async_concurrent", new StrategyMetrics());

        strategies.forEach((name, metrics) -> {
            Gauge.builder("users_strategy_avg_time_s", metrics, StrategyMetrics::getAverageTimeS)
                    .description("Average time in seconds per strategy execution")
                    .tag("strategy", name)
                    .register(registry);

            Gauge.builder("users_strategy_avg_throughput", metrics, StrategyMetrics::getAverageThroughput)
                    .description("Average throughput (records/second) by strategy")
                    .tag("strategy", name)
                    .register(registry);

            Gauge.builder("users_strategy_threads_used", metrics, StrategyMetrics::getThreadsUsed)
                    .description("Average number of distinct threads used per strategy")
                    .tag("strategy", name)
                    .register(registry);

            Gauge.builder("users_strategy_total_runs", metrics, StrategyMetrics::getTotalRuns)
                    .description("Total number of runs per strategy")
                    .tag("strategy", name)
                    .register(registry);
        });
    }

    public void recordProcessed(String strategy, int count, double durationS, String threadName) {
        StrategyMetrics metrics = strategies.get(strategy);
        metrics.record(count, durationS, threadName);
    }

    public void addActiveThreadAsync(String threadName) {
        strategies.get("async_concurrent").addActiveThread(threadName);
    }
    public void resetThreads(String strategy) { strategies.get(strategy).resetActiveThreads(); }
}
