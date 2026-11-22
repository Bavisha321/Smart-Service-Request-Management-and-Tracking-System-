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

import java.time.LocalDateTime;
import java.util.List;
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

    @EntityGraph(attributePaths = {"customer", "assignedTo"})
    @Query("""
            SELECT r FROM ServiceRequest r
            WHERE (:status IS NULL OR r.status = :status)
              AND (:priority IS NULL OR r.priority = :priority)
              AND (:category IS NULL OR r.category = :category)
              AND (:assignedToId IS NULL OR r.assignedTo.id = :assignedToId)
              AND (:customerId IS NULL OR r.customer.id = :customerId)
              AND (:unassigned = FALSE OR r.assignedTo IS NULL)
              AND (:overdue = FALSE
                   OR (r.dueDate < :now AND r.status NOT IN :finished))
              AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.customer.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<ServiceRequest> searchForAdmin(@Param("status") Status status,
                                        @Param("priority") Priority priority,
                                        @Param("category") Category category,
                                        @Param("assignedToId") Long assignedToId,
                                        @Param("customerId") Long customerId,
                                        @Param("unassigned") boolean unassigned,
                                        @Param("overdue") boolean overdue,
                                        @Param("search") String search,
                                        @Param("now") LocalDateTime now,
                                        @Param("finished") List<Status> finished,
                                        Pageable pageable);


    @Query("SELECT r.status, COUNT(r) FROM ServiceRequest r GROUP BY r.status")
    List<Object[]> countByStatusGrouped();

    @Query("SELECT r.priority, COUNT(r) FROM ServiceRequest r GROUP BY r.priority")
    List<Object[]> countByPriorityGrouped();

    @Query("SELECT r.category, COUNT(r) FROM ServiceRequest r GROUP BY r.category")
    List<Object[]> countByCategoryGrouped();

    @Query("""
            SELECT COUNT(r) FROM ServiceRequest r
            WHERE r.dueDate < :now AND r.status NOT IN :finished
            """)
    long countOverdue(@Param("now") LocalDateTime now,
                      @Param("finished") List<Status> finished);

    @Query("SELECT r.status, COUNT(r) FROM ServiceRequest r WHERE r.customer.id = :customerId GROUP BY r.status")
    List<Object[]> countByStatusForCustomer(@Param("customerId") Long customerId);

    @Query("""
            SELECT COUNT(r) FROM ServiceRequest r
            WHERE r.customer.id = :customerId
              AND r.dueDate < :now AND r.status NOT IN :finished
            """)
    long countOverdueForCustomer(@Param("customerId") Long customerId,
                                 @Param("now") LocalDateTime now,
                                 @Param("finished") List<Status> finished);

    @Query("SELECT r.status, COUNT(r) FROM ServiceRequest r WHERE r.assignedTo.id = :workerId GROUP BY r.status")
    List<Object[]> countByStatusForWorker(@Param("workerId") Long workerId);

    @Query("""
            SELECT COUNT(r) FROM ServiceRequest r
            WHERE r.assignedTo.id = :workerId
              AND r.dueDate < :now AND r.status NOT IN :finished
            """)
    long countOverdueForWorker(@Param("workerId") Long workerId,
                               @Param("now") LocalDateTime now,
                               @Param("finished") List<Status> finished);
}