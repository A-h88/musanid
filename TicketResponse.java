package com.musanid.helpdesk.web.dto;

import com.musanid.helpdesk.domain.Ticket;

import java.time.LocalDateTime;

/** What the REST API returns for a ticket. Entities are never returned directly. */
public record TicketResponse(
        Long id,
        String title,
        String description,
        String location,
        int affectedUsers,
        String category,
        double aiConfidence,
        String priority,
        String priorityReason,
        String status,
        String createdBy,
        String assignedTo,
        String resolutionNote,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt) {

    public static TicketResponse from(Ticket t) {
        return new TicketResponse(
                t.getId(), t.getTitle(), t.getDescription(), t.getLocation(), t.getAffectedUsers(),
                t.getCategory().name(), Math.round(t.getAiConfidence() * 100) / 100.0,
                t.getPriority().name(), t.getPriorityReason(), t.getStatus().name(),
                t.getCreatedBy().getFullName(),
                t.getAssignedTo() == null ? null : t.getAssignedTo().getFullName(),
                t.getResolutionNote(), t.getCreatedAt(), t.getResolvedAt());
    }
}
