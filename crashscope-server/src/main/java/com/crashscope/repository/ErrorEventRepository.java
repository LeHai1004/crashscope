package com.crashscope.repository;

import com.crashscope.model.ErrorEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ErrorEventRepository extends JpaRepository<ErrorEvent, UUID> {
    Page<ErrorEvent> findByApplicationId(UUID appId, Pageable pageable);
}
