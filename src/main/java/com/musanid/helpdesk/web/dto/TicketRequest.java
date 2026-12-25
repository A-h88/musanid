package com.musanid.helpdesk.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data an employee sends to open a ticket. Every rule is checked on the server
 * with Bean Validation, even if the browser already checked it.
 */
public class TicketRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 120, message = "Title must be 5 to 120 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000, message = "Description must be 10 to 2000 characters")
    private String description;

    @Size(max = 80, message = "Location must be at most 80 characters")
    private String location;

    @Min(value = 1, message = "At least 1 user must be affected")
    @Max(value = 5000, message = "Affected users cannot be more than 5000")
    private int affectedUsers = 1;

    public TicketRequest() {
    }

    public TicketRequest(String title, String description, String location, int affectedUsers) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.affectedUsers = affectedUsers;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getAffectedUsers() { return affectedUsers; }
    public void setAffectedUsers(int affectedUsers) { this.affectedUsers = affectedUsers; }
}
