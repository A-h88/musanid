package com.musanid.helpdesk.repository;

import com.musanid.helpdesk.domain.KnowledgeArticle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {
}
