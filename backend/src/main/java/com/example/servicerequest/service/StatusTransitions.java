package com.example.servicerequest.service;

import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class StatusTransitions {

    private static final Map<Status, Set<Status>> ALLOWED = new EnumMap<>(Status.class);

    static {
        ALLOWED.put(Status.PENDING, EnumSet.of(Status.ASSIGNED, Status.CANCELLED));
        ALLOWED.put(Status.ASSIGNED, EnumSet.of(Status.IN_PROGRESS, Status.PENDING, Status.CANCELLED));
        ALLOWED.put(Status.IN_PROGRESS, EnumSet.of(Status.ON_HOLD, Status.RESOLVED));
        ALLOWED.put(Status.ON_HOLD, EnumSet.of(Status.IN_PROGRESS));
        ALLOWED.put(Status.RESOLVED, EnumSet.of(Status.CLOSED, Status.IN_PROGRESS));
        ALLOWED.put(Status.CLOSED, EnumSet.noneOf(Status.class));
        ALLOWED.put(Status.CANCELLED, EnumSet.noneOf(Status.class));
    }

    private StatusTransitions() {
    }

    public static boolean canTransition(Status from, Status to) {
        return ALLOWED.get(from).contains(to);
    }

    public static void require(Status from, Status to) {
        if (!canTransition(from, to)) {
            throw new BadRequestException("Cannot change status from " + from + " to " + to);
        }
    }
}