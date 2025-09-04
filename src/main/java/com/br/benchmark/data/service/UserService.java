package com.br.benchmark.data.service;

import com.br.benchmark.data.domain.User;
import com.br.benchmark.data.dto.UserDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface UserService {

    List<UserDto> findAllUsers();

    List<UserDto> fetchFakeUsersRepeated();

    List<UserDto> fetchFakeUsersNew();

    void save(User user);

    int saveAllSequentially();

    int saveAllInBatchesOf200();

    CompletableFuture<List<User>> saveAllAsyncConcurrent();
}
