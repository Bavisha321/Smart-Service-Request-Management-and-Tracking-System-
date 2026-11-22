package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.AdminDashboardResponse;
import com.example.servicerequest.dto.response.CustomerDashboardResponse;
import com.example.servicerequest.dto.response.WorkerDashboardResponse;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.repository.FeedbackRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final List<Status> FINISHED =
            List.of(Status.RESOLVED, Status.CLOSED, Status.CANCELLED);

    private final UserRepository userRepository;
    private final ServiceRequestRepository requestRepository;
    private final FeedbackRepository feedbackRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse adminDashboard() {
        Map<String, Long> byStatus = toCountMap(Status.class, requestRepository.countByStatusGrouped());
        Map<String, Long> byPriority = toCountMap(Priority.class, requestRepository.countByPriorityGrouped());
        Map<String, Long> byCategory = toCountMap(Category.class, requestRepository.countByCategoryGrouped());
        Map<String, Long> usersByRole = toCountMap(Role.class, userRepository.countByRoleGrouped());

        long overdue = requestRepository.countOverdue(LocalDateTime.now(), FINISHED);
        Double average = feedbackRepository.averageRating();
        Double rounded = (average == null) ? null : Math.round(average * 100.0) / 100.0;

        return new AdminDashboardResponse(
                sum(byStatus),
                countOf(byStatus, Status.PENDING),
                overdue,
                byStatus,
                byPriority,
                byCategory,
                usersByRole,
                userRepository.countByActive(false),
                feedbackRepository.count(),
                rounded
        );
    }

    @Transactional(readOnly = true)
    public CustomerDashboardResponse customerDashboard(String email) {
        User customer = getUser(email);
        Map<String, Long> byStatus = toCountMap(Status.class,
                requestRepository.countByStatusForCustomer(customer.getId()));
        long overdue = requestRepository.countOverdueForCustomer(
                customer.getId(), LocalDateTime.now(), FINISHED);

        long open = countOf(byStatus, Status.PENDING, Status.ASSIGNED, Status.IN_PROGRESS, Status.ON_HOLD);
        return new CustomerDashboardResponse(sum(byStatus), open, overdue, byStatus);
    }

    @Transactional(readOnly = true)
    public WorkerDashboardResponse workerDashboard(String email) {
        User worker = getUser(email);
        Map<String, Long> byStatus = toCountMap(Status.class,
                requestRepository.countByStatusForWorker(worker.getId()));
        long overdue = requestRepository.countOverdueForWorker(
                worker.getId(), LocalDateTime.now(), FINISHED);

        long active = countOf(byStatus, Status.ASSIGNED, Status.IN_PROGRESS, Status.ON_HOLD);
        long completed = countOf(byStatus, Status.RESOLVED, Status.CLOSED);
        return new WorkerDashboardResponse(sum(byStatus), active, completed, overdue, byStatus);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    // Builds {ENUM_NAME: count} for every value of the enum, using 0 where the database has no rows.
    private static <E extends Enum<E>> Map<String, Long> toCountMap(Class<E> enumClass, List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (E value : enumClass.getEnumConstants()) {
            result.put(value.name(), 0L);
        }
        for (Object[] row : rows) {
            result.put(((Enum<?>) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    private static long sum(Map<String, Long> counts) {
        long total = 0;
        for (Long value : counts.values()) {
            total += value;
        }
        return total;
    }

    private static long countOf(Map<String, Long> counts, Status... statuses) {
        long total = 0;
        for (Status status : statuses) {
            total += counts.get(status.name());
        }
        return total;
    }
}