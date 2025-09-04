package com.br.benchmark.data.service.impl;

import com.br.benchmark.data.domain.User;
import com.br.benchmark.data.metrics.UserMetrics;
import com.br.benchmark.data.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class UserServiceAsyncImpl {

    @Autowired
    UserMetrics userMetrics;

    @Autowired
    private UserRepository userRepository;

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<List<User>> saveChunkAsync(List<User> usersChunk) {
        String threadName = Thread.currentThread().getName();
        userMetrics.addActiveThreadAsync(threadName);
        List<User> saved = userRepository.saveAll(usersChunk);
        return CompletableFuture.completedFuture(saved);
    }
}
