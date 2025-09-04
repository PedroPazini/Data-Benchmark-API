package com.br.benchmark.data.repository;

import com.br.benchmark.data.domain.User;
import com.br.benchmark.data.dto.UserDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT new com.br.benchmark.data.dto.UserDto(" +
            "u.id, u.name, u.address, u.email) FROM User u")
    List<UserDto> findAllUsersDtos();
}
