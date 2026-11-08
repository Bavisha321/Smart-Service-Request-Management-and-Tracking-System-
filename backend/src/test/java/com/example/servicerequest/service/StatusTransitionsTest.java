package com.example.servicerequest.service;

import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StatusTransitionsTest {

    private static final Set<String> ALLOWED = Set.of(
            "PENDING>ASSIGNED", "PENDING>CANCELLED",
            "ASSIGNED>IN_PROGRESS", "ASSIGNED>PENDING", "ASSIGNED>CANCELLED",
            "IN_PROGRESS>ON_HOLD", "IN_PROGRESS>RESOLVED",
            "ON_HOLD>IN_PROGRESS",
            "RESOLVED>CLOSED", "RESOLVED>IN_PROGRESS");

    @ParameterizedTest
    @CsvSource({
            "PENDING,ASSIGNED", "PENDING,CANCELLED",
            "ASSIGNED,IN_PROGRESS", "ASSIGNED,PENDING", "ASSIGNED,CANCELLED",
            "IN_PROGRESS,ON_HOLD", "IN_PROGRESS,RESOLVED",
            "ON_HOLD,IN_PROGRESS",
            "RESOLVED,CLOSED", "RESOLVED,IN_PROGRESS"
    })
    void allowedTransitionsAreAccepted(Status from, Status to) {
        assertTrue(StatusTransitions.canTransition(from, to));
        assertDoesNotThrow(() -> StatusTransitions.require(from, to));
    }

    @Test
    void everyOtherTransitionIsRejected() {
        for (Status from : Status.values()) {
            for (Status to : Status.values()) {
                if (!ALLOWED.contains(from + ">" + to)) {
                    assertFalse(StatusTransitions.canTransition(from, to), from + " to " + to);
                    assertThrows(BadRequestException.class, () -> StatusTransitions.require(from, to));
                }
            }
        }
    }
}