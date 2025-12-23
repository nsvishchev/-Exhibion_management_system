package com.project.exhibition_management.DTO.Exhibition;

import com.project.exhibition_management.Entity.Exhibition;
import com.project.exhibition_management.Entity.User;
import com.project.exhibition_management.Repository.ExhibitionRepository;
import com.project.exhibition_management.Repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
public class ExhibitionMapper {
    @Autowired
    private ExhibitionRepository exhibitionRepository;

    @Autowired
    private TicketRepository ticketRepository;

    public ExhibitionResponse toResponse(Exhibition exhibition){
        if(exhibition == null) return null;

        return new ExhibitionResponse(
                exhibition.getId(),
                exhibition.getTitle(),
                exhibition.getDescription(),
                exhibition.getStatus(),
                exhibition.getStartDate(),
                exhibition.getEndTime(),
                exhibition.getLocation(),
                toModeratorInfo(exhibition.getModerator()),
                exhibition.getCreatedAt(),
                exhibition.getUpdatedAt()
        );
    }
    public Exhibition toEntity(ExhibitionRequest request){
        User moderator = exhibitionRepository.findById(request.moderatorId())
                .orElseThrow(() -> new NoSuchElementException(request.moderatorId().toString())).getModerator();

        return Exhibition.builder()
                .title(request.title())
                .description(request.description())
                .status(request.status())
                .startDate(request.startDate())
                .endTime(request.endTime())
                .location(request.location())
                .moderator(moderator)
                .build();
    }
    public void updateEntity(String title, ExhibitionUpdateRequest request){
        Exhibition exhibition = exhibitionRepository.findByTitle(title)
                .orElseThrow(() -> new NoSuchElementException("Exhibition not foud!") );

        if(request.title() != null) exhibition.setTitle(request.title());
        if (request.description() != null) exhibition.setDescription(request.description());
        if (request.status() != null) exhibition.setStatus(request.status());
        if (request.startDate() != null) exhibition.setStartDate(request.startDate());
        if (request.endTime() != null) exhibition.setEndTime(request.endTime());
        if (request.location() != null) exhibition.setLocation(request.location());
        if(request.moderatorId() != null){
            User moderator = exhibitionRepository.findById(request.moderatorId())
                    .orElseThrow(() -> new NoSuchElementException(request.moderatorId().toString())).getModerator();
            exhibition.setModerator(moderator);
        }

    }

    private ExhibitionResponse.ModeratorInfo toModeratorInfo(User user){
        if(user == null) return null;

        return new ExhibitionResponse.ModeratorInfo(user.getId(), user.getUsername(), user.getEmail());
    }
}
