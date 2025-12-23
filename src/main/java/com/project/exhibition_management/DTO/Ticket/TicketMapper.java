package com.project.exhibition_management.DTO.Ticket;

import com.project.exhibition_management.Entity.Ticket;
import com.project.exhibition_management.Entity.User;
import com.project.exhibition_management.Entity.Exhibition;
import com.project.exhibition_management.Repository.UserRepository;
import com.project.exhibition_management.Repository.ExhibitionRepository;
import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
public class TicketMapper {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExhibitionRepository exhibitionRepository;

    public TicketResponse toResponse(Ticket ticket) {
        if (ticket == null) return null;

        return new TicketResponse(
                ticket.getId(),
                ticket.getUser() != null ? ticket.getUser().getId() : null,
                ticket.getUser() != null ? ticket.getUser().getUsername() : null,
                ticket.getExhibition() != null ? ticket.getExhibition().getId() : null,
                ticket.getExhibition() != null ? ticket.getExhibition().getTitle() : null,
                ticket.getPurchaseDate(),
                ticket.getStatus(),
                ticket.getCreatedAt()
        );
    }

    public TicketAdminResponse toAdminResponse(Ticket ticket) {
        if (ticket == null) return null;

        UserResponse userResponse = ticket.getUser() != null ?
                new UserResponse(
                        ticket.getUser().getId(),
                        ticket.getUser().getUsername(),
                        ticket.getUser().getEmail(),
                        ticket.getUser().getRole(),
                        ticket.getUser().getCreatedAt()
                ) : null;

        ExhibitionResponse exhibitionResponse = ticket.getExhibition() != null ?
                new ExhibitionResponse(
                        ticket.getExhibition().getId(),
                        ticket.getExhibition().getTitle(),
                        ticket.getExhibition().getDescription(),
                        ticket.getExhibition().getStatus(),
                        ticket.getExhibition().getStartDate(),
                        ticket.getExhibition().getEndTime(),
                        ticket.getExhibition().getLocation(),
                        null, // moderator info - можно добавить при необходимости
                        ticket.getExhibition().getCreatedAt(),
                        ticket.getExhibition().getUpdatedAt()
                ) : null;

        return new TicketAdminResponse(
                ticket.getId(),
                userResponse,
                exhibitionResponse,
                ticket.getPurchaseDate(),
                ticket.getStatus(),
                ticket.getCreatedAt()
        );
    }

    public Ticket toEntity(TicketRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + request.userId()));

        Exhibition exhibition = exhibitionRepository.findById(request.exhibitionId())
                .orElseThrow(() -> new NoSuchElementException("Exhibition not found with id: " + request.exhibitionId()));

        return Ticket.builder()
                .user(user)
                .exhibition(exhibition)
                .status(request.status() != null ? request.status() : com.project.exhibition_management.Entity.TicketStatus.BOOKED)
                .build();
    }

    public void updateEntity(Long ticketId, TicketUpdateRequest request) {
        Ticket ticket = userRepository.findById(ticketId)
                .orElseThrow(() -> new NoSuchElementException("Ticket not found with id: " + ticketId))
                .getTickets().stream()
                .filter(t -> t.getId().equals(ticketId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Ticket not found with id: " + ticketId));

        if (request.userId() != null && !request.userId().equals(ticket.getUser().getId())) {
            User newUser = userRepository.findById(request.userId())
                    .orElseThrow(() -> new NoSuchElementException("User not found with id: " + request.userId()));
            ticket.setUser(newUser);
        }

        if (request.exhibitionId() != null && !request.exhibitionId().equals(ticket.getExhibition().getId())) {
            Exhibition newExhibition = exhibitionRepository.findById(request.exhibitionId())
                    .orElseThrow(() -> new NoSuchElementException("Exhibition not found with id: " + request.exhibitionId()));
            ticket.setExhibition(newExhibition);
        }

        if (request.status() != null) {
            ticket.setStatus(request.status());
        }
    }
}