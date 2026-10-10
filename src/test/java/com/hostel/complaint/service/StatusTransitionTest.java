package com.hostel.complaint.service;

import com.hostel.complaint.model.ComplaintStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Complaint Status Transition Logic Tests")
public class StatusTransitionTest {

    @Test
    @DisplayName("Should allow valid forward transitions from SUBMITTED")
    public void testValidSubmittedTransitions() {
        assertTrue(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.UNDER_REVIEW));
        assertTrue(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.ASSIGNED));
        assertTrue(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.CLOSED));
        assertFalse(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.SUBMITTED));
    }

    @Test
    @DisplayName("Should allow progression from ASSIGNED to IN_PROGRESS and RESOLVED")
    public void testAssignedProgression() {
        assertTrue(ComplaintStatus.ASSIGNED.canTransitionTo(ComplaintStatus.IN_PROGRESS));
        assertTrue(ComplaintStatus.ASSIGNED.canTransitionTo(ComplaintStatus.RESOLVED));
    }

    @Test
    @DisplayName("Should allow reopening from RESOLVED to IN_PROGRESS")
    public void testReopeningResolved() {
        assertTrue(ComplaintStatus.RESOLVED.canTransitionTo(ComplaintStatus.IN_PROGRESS));
        assertTrue(ComplaintStatus.RESOLVED.canTransitionTo(ComplaintStatus.CLOSED));
    }

    @Test
    @DisplayName("Closed complaints should not allow transitions")
    public void testTerminalClosedState() {
        for (ComplaintStatus s : ComplaintStatus.values()) {
            assertFalse(ComplaintStatus.CLOSED.canTransitionTo(s));
        }
    }
}
