package com.project.exhibition_management.service;

import com.project.exhibition_management.DTO.Ticket.TicketAdminResponse;
import com.project.exhibition_management.DTO.Ticket.TicketMapper;
import com.project.exhibition_management.DTO.Ticket.TicketRequest;
import com.project.exhibition_management.DTO.Ticket.TicketResponse;
import com.project.exhibition_management.DTO.Ticket.TicketUpdateRequest;
import com.project.exhibition_management.Entity.Ticket;
import com.project.exhibition_management.Entity.TicketStatus;
import com.project.exhibition_management.Repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;

    public TicketResponse createTicket(TicketRequest request) {
        // Проверка на дубликат билета
        if (ticketRepository.existsByUserIdAndExhibitionId(request.userId(), request.exhibitionId())) {
            throw new IllegalArgumentException("Ticket already exists for this user and exhibition");
        }

        Ticket ticket = ticketMapper.toEntity(request);
        ticketRepository.save(ticket);
        return ticketMapper.toResponse(ticket);
    }

    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(ticketMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<TicketAdminResponse> getAllTicketsAdmin() {
        return ticketRepository.findAll().stream()
                .map(ticketMapper::toAdminResponse)
                .collect(Collectors.toList());
    }

    public Optional<TicketResponse> getTicketById(Long id) {
        return ticketRepository.findById(id)
                .map(ticketMapper::toResponse);
    }

    public Optional<TicketAdminResponse> getTicketByIdAdmin(Long id) {
        return ticketRepository.findById(id)
                .map(ticketMapper::toAdminResponse);
    }

    public List<TicketResponse> getTicketsByUserId(Long userId) {
        return ticketRepository.findByUserId(userId).stream()
                .map(ticketMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getTicketsByExhibitionId(Long exhibitionId) {
        return ticketRepository.findByExhibitionId(exhibitionId).stream()
                .map(ticketMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status).stream()
                .map(ticketMapper::toResponse)
                .collect(Collectors.toList());
    }

    public TicketResponse updateTicket(Long id, TicketUpdateRequest request) {
        ticketMapper.updateEntity(id, request);
        Ticket updatedTicket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        return ticketMapper.toResponse(updatedTicket);
    }

    public TicketResponse updateTicketStatus(Long id, TicketStatus status) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus(status);
        ticketRepository.save(ticket);
        return ticketMapper.toResponse(ticket);
    }

    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }

    public boolean existsByUserIdAndExhibitionId(Long userId, Long exhibitionId) {
        return ticketRepository.existsByUserIdAndExhibitionId(userId, exhibitionId);
    }

    public Long countTicketsByExhibitionId(Long exhibitionId) {
        return (long) ticketRepository.findByExhibitionId(exhibitionId).size();
    }

    public Long countTicketsByUserId(Long userId) {
        return (long) ticketRepository.findByUserId(userId).size();
    }
}