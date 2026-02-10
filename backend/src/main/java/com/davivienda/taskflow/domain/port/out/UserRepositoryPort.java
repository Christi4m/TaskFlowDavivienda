package com.davivienda.taskflow.domain.port.out;

import com.davivienda.taskflow.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> searchByNameOrEmail(String query);
}
