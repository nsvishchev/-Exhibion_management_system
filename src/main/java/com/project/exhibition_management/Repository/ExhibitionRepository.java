package com.project.exhibition_management.Repository;

import com.project.exhibition_management.Entity.Exhibition;
import com.project.exhibition_management.Entity.ExhibitionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExhibitionRepository extends JpaRepository<Exhibition, Long> {
    List<Exhibition> findByStatus(ExhibitionStatus status);
    List<Exhibition> findByStartDateAfter(LocalDateTime date);
    Optional<Exhibition> findById(Long id);
    Optional<Exhibition> findByTitle(String name);
    List<Exhibition> findByModeratorId(Long moderatorId);
}