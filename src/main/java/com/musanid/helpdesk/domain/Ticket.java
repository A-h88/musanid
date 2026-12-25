package com.musanid.helpdesk.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A support request raised by an employee. */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(length = 80)
    private String location;

    @Column(name = "affected_users", nullable = false)
    private int affectedUsers = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    @Column(name = "ai_confidence", nullable = false)
    private double aiConfidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    @Column(name = "priority_reason", length = 200)
    private String priorityReason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status = TicketStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @Column(name = "resolution_note", length = 1000)
    private String resolutionNote;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    protected Ticket() {
    }

    public Ticket(String title, String description, String location, int affectedUsers, User createdBy) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.affectedUsers = affectedUsers;
        this.createdBy = createdBy;
    }

    @PreUpdate
    void touch() {
        updatedAt = LocalDateTime.now();
    }

    /** Hours left before the SLA for this priority is missed (negative = overdue). */
    public long hoursToDeadline() {
        LocalDateTime deadline = createdAt.plusHours(priority.getSlaHours());
        return java.time.Duration.between(LocalDateTime.now(), deadline).toHours();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public int getAffectedUsers() { return affectedUsers; }
    public Category getCategory() { return category; }
    public double getAiConfidence() { return aiConfidence; }
    public Priority getPriority() { return priority; }
    public String getPriorityReason() { return priorityReason; }
    public TicketStatus getStatus() { return status; }
    public User getCreatedBy() { return createdBy; }
    public User getAssignedTo() { return assignedTo; }
    public String getResolutionNote() { return resolutionNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }

    public void setCategory(Category category) { this.category = category; }
    public void setAiConfidence(double aiConfidence) { this.aiConfidence = aiConfidence; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public void setPriorityReason(String priorityReason) { this.priorityReason = priorityReason; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
