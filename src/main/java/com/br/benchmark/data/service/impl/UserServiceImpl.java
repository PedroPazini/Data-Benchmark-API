package com.br.benchmark.data.service.impl;

import com.br.benchmark.data.client.FakeApiClient;
import com.br.benchmark.data.domain.User;
import com.br.benchmark.data.dto.UserDto;
import com.br.benchmark.data.mapper.UserMapper;
import com.br.benchmark.data.metrics.UserMetrics;
import com.br.benchmark.data.repository.UserRepository;
import com.br.benchmark.data.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMetrics userMetrics;

    @Autowired
    private UserServiceAsyncImpl userServiceAsync;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private FakeApiClient fakeApiClient;

    @Override
    public List<UserDto> findAllUsers() {
        return userRepository.findAllUsersDtos();
    }

    @Override
    public List<UserDto> fetchFakeUsersRepeated() {
        return fakeApiClient.fetchUsersRepeated();
    }

    @Override
    public List<UserDto> fetchFakeUsersNew() {
        return fakeApiClient.fetchUsers();
    }

    @Override
    public void save(User user) {
        userRepository.save(user);
    }

    @Override
    public int saveAllSequentially() {
        List<UserDto> users = fetchFakeUsersRepeated();

        users.forEach(dto -> {
            User entity = UserMapper.toEntity(dto);
            save(entity);
        });

        return users.size();
    }

    @Override
    public int saveAllInBatchesOf200() {
        List<User> users = fetchFakeUsersRepeated().stream().map(UserMapper::toEntity).toList();

        int batchSize = 200;
        for (int i = 0; i < users.size(); i += batchSize) {
            int end = Math.min(i + batchSize, users.size());
            List<User> batch = users.subList(i, end);

            userRepository.saveAll(batch);
            userRepository.flush();
            entityManager.clear();
        }

        return users.size();
    }

    @Override
    public CompletableFuture<List<User>> saveAllAsyncConcurrent() {
        List<User> users = fetchFakeUsersRepeated().stream()
                .map(UserMapper::toEntity)
                .toList();

        int chunkSize = 200;
        List<List<User>> chunks = new ArrayList<>();
        for (int i = 0; i < users.size(); i += chunkSize) {
            chunks.add(users.subList(i, Math.min(i + chunkSize, users.size())));
        }

        List<CompletableFuture<List<User>>> futures = chunks.stream()
                .map(userServiceAsync::saveChunkAsync)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .flatMap(List::stream)
                        .toList());
    }
}
