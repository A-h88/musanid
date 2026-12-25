package com.musanid.helpdesk.repository;

import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.TicketHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    List<TicketHistory> findByTicketOrderByCreatedAtAsc(Ticket ticket);
}
