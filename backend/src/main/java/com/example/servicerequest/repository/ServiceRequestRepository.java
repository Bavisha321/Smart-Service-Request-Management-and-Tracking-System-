package com.example.servicerequest.repository;

import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    @EntityGraph(attributePaths = {"customer", "assignedTo"})
    Optional<ServiceRequest> findByIdAndCustomerId(Long id, Long customerId);

    @EntityGraph(attributePaths = {"customer", "assignedTo"})
    Optional<ServiceRequest> findByIdAndAssignedToId(Long id, Long workerId);

    @EntityGraph(attributePaths = {"customer", "assignedTo"})
    @Query("SELECT r FROM ServiceRequest r WHERE r.id = :id")
    Optional<ServiceRequest> findWithPartiesById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "assignedTo"})
    @Query("""
            SELECT r FROM ServiceRequest r
            WHERE r.customer.id = :customerId
              AND (:status IS NULL OR r.status = :status)
              AND (:category IS NULL OR r.category = :category)
              AND (:priority IS NULL OR r.priority = :priority)
              AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<ServiceRequest> searchForCustomer(@Param("customerId") Long customerId,
                                           @Param("status") Status status,
                                           @Param("category") Category category,
                                           @Param("priority") Priority priority,
                                           @Param("search") String search,
                                           Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "assignedTo"})
    @Query("""
            SELECT r FROM ServiceRequest r
            WHERE r.assignedTo.id = :workerId
              AND (:status IS NULL OR r.status = :status)
            """)
    Page<ServiceRequest> searchForWorker(@Param("workerId") Long workerId,
                                         @Param("status") Status status,
                                         Pageable pageable);
}