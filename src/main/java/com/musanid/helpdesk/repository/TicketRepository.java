package com.musanid.helpdesk.repository;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.TicketStatus;
import com.musanid.helpdesk.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCreatedByOrderByCreatedAtDesc(User createdBy);

    List<Ticket> findByStatusIn(Collection<TicketStatus> statuses);

    List<Ticket> findByAssignedToAndStatusIn(User technician, Collection<TicketStatus> statuses);

    long countByStatus(TicketStatus status);

    long countByCategory(Category category);

    long countByAssignedToAndStatusIn(User technician, Collection<TicketStatus> statuses);

    @Query("select t from Ticket t order by t.createdAt desc")
    List<Ticket> findAllNewestFirst();
}
