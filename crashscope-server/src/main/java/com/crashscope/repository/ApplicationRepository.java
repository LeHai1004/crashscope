package com.crashscope.repository;

import com.crashscope.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    List<Application> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Application> findByIdAndUserId(UUID id, UUID userId);
    Optional<Application> findByDsnKey(String dsnKey);
    boolean existsBySlug(String slug);
}
