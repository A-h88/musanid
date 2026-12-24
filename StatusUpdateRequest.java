package com.musanid.helpdesk.web.dto;

import com.musanid.helpdesk.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Request to move a ticket to a new status. A note is required when resolving. */
public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private TicketStatus status;

    @Size(max = 1000, message = "Note must be at most 1000 characters")
    private String note;

    public StatusUpdateRequest() {
    }

    public StatusUpdateRequest(TicketStatus status, String note) {
        this.status = status;
        this.note = note;
    }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
