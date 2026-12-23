package com.danzo.backend.setup;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SetupRepo extends JpaRepository<Setup,Long> {
    List<Setup> findAllByUserId(Long userId);
    Optional<Setup> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);
}
