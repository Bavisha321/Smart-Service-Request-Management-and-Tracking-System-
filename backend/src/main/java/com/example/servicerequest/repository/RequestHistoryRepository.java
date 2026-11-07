package com.example.servicerequest.repository;

import com.example.servicerequest.entity.RequestHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestHistoryRepository extends JpaRepository<RequestHistory, Long> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<RequestHistory> findByRequestIdOrderByCreatedAtAscIdAsc(Long requestId);
}