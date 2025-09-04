package com.br.benchmark.data.client;

import com.br.benchmark.data.dto.ApiResponse;
import com.br.benchmark.data.dto.UserDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
public class FakeApiClient {

    private final RestTemplate restTemplate;

    public FakeApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<UserDto> fetchUsers() {
        String url = "http://localhost:8081/api/v1/users/fake/all/new";

        ResponseEntity<ApiResponse<UserDto[]>> response =
                restTemplate.exchange(url, HttpMethod.GET, null,
                        new ParameterizedTypeReference<ApiResponse<UserDto[]>>() {});

        UserDto[] users = Objects.requireNonNull(response.getBody()).getData();
        return Arrays.asList(users);
    }

    public List<UserDto> fetchUsersRepeated() {
        String url = "http://localhost:8081/api/v1/users/fake/all/same";

        ResponseEntity<ApiResponse<UserDto[]>> response =
                restTemplate.exchange(url, HttpMethod.GET, null,
                        new ParameterizedTypeReference<ApiResponse<UserDto[]>>() {});

        UserDto[] users = Objects.requireNonNull(response.getBody()).getData();
        return Arrays.asList(users);
    }
}
