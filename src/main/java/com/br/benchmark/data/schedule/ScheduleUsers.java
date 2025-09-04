package com.br.benchmark.data.schedule;

import com.br.benchmark.data.service.BenchmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduleUsers {

    @Autowired
    private BenchmarkService benchmarkService;

    @Scheduled(fixedDelay = 30000)
    public void benchmarks(){
        benchmarkService.runBenchmarks();
    }
}
