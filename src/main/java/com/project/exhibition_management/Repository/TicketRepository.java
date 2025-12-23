package com.project.exhibition_management.Repository;

import com.project.exhibition_management.Entity.Ticket;
import com.project.exhibition_management.Entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserId(Long userId);
    List<Ticket> findByExhibitionId(Long exhibitionId);
    List<Ticket> findByStatus(TicketStatus status);
    Optional<Ticket> findByUserIdAndExhibitionId(Long userId, Long exhibitionId);
    boolean existsByUserIdAndExhibitionId(Long userId, Long exhibitionId);
}