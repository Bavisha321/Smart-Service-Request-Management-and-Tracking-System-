package com.example.servicerequest.repository;

import com.example.servicerequest.entity.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    boolean existsByRequestId(Long requestId);

    @EntityGraph(attributePaths = {"request", "customer"})
    Optional<Feedback> findByRequestId(Long requestId);

    @EntityGraph(attributePaths = {"request", "customer"})
    @Query("SELECT f FROM Feedback f")
    Page<Feedback> findAllWithDetails(Pageable pageable);

    @Query("SELECT AVG(f.rating) FROM Feedback f")
    Double averageRating();
}