package com.musanid.helpdesk.repository;

import com.musanid.helpdesk.domain.Comment;
import com.musanid.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTicketOrderByCreatedAtAsc(Ticket ticket);
}
