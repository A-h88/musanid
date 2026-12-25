package com.musanid.helpdesk.service;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Priority;
import com.musanid.helpdesk.domain.Role;
import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.TicketStatus;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.repository.TicketRepository;
import com.musanid.helpdesk.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Statistics for the admin dashboard.
 * Owner: Talal Al-Otaibi (technician workflow and dashboard).
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final TicketRepository tickets;
    private final UserRepository users;

    public DashboardService(TicketRepository tickets, UserRepository users) {
        this.tickets = tickets;
        this.users = users;
    }

    public DashboardStats stats() {
        List<Ticket> all = tickets.findAll();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus s : TicketStatus.values()) {
            byStatus.put(s.name(), tickets.countByStatus(s));
        }
        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (Category c : Category.values()) {
            byCategory.put(c.name(), tickets.countByCategory(c));
        }
        long openCritical = all.stream()
                .filter(t -> t.getPriority() == Priority.CRITICAL)
                .filter(t -> t.getStatus() == TicketStatus.OPEN || t.getStatus() == TicketStatus.IN_PROGRESS)
                .count();
        double avgHours = all.stream()
                .filter(t -> t.getResolvedAt() != null)
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average().orElse(0) / 60.0;

        Map<String, Long> perTech = new LinkedHashMap<>();
        for (User tech : users.findByRoleAndEnabledTrue(Role.TECHNICIAN)) {
            perTech.put(tech.getFullName(), tickets.countByAssignedToAndStatusIn(tech,
                    EnumSet.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS)));
        }
        return new DashboardStats(all.size(), byStatus, byCategory, openCritical,
                Math.round(avgHours * 10) / 10.0, perTech);
    }
}
