package com.project.exhibition_management.Contoller;

import com.project.exhibition_management.DTO.Ticket.TicketRequest;
import com.project.exhibition_management.DTO.Ticket.TicketResponse;
import com.project.exhibition_management.Entity.TicketStatus;
import com.project.exhibition_management.Services.AuthService;
import com.project.exhibition_management.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Validated
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private AuthService authService; // Добавляем AuthService

    // Купить/забронировать билет
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse createTicket(@Valid @RequestBody TicketRequest request) {
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not authenticated");
        }

        // Пользователь может покупать билеты только для себя
        TicketRequest ticketRequest = new TicketRequest(
                currentUserId, // Используем ID текущего пользователя
                request.exhibitionId(),
                request.status()
        );

        return ticketService.createTicket(ticketRequest);
    }

    // Получить мои билеты
    @GetMapping("/my-tickets")
    @ResponseStatus(HttpStatus.OK)
    public List<TicketResponse> getMyTickets() {
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not authenticated");
        }

        return ticketService.getTicketsByUserId(currentUserId);
    }

    // Получить информацию о конкретном билете (только если он принадлежит пользователю)
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<TicketResponse> getTicketById(@PathVariable Long id) {
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not authenticated");
        }

        Optional<TicketResponse> ticket = ticketService.getTicketById(id);
        // Проверяем, принадлежит ли билет текущему пользователю
        if (ticket.isPresent() && ticket.get().userId().equals(currentUserId)) {
            return ticket;
        }
        return Optional.empty();
    }

    // Отменить билет (изменить статус на CANCELLED)
    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public TicketResponse cancelTicket(@PathVariable Long id) {
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not authenticated");
        }

        // Проверяем, принадлежит ли билет пользователю
        Optional<TicketResponse> ticket = ticketService.getTicketById(id);
        if (ticket.isPresent() && ticket.get().userId().equals(currentUserId)) {
            return ticketService.updateTicketStatus(id, TicketStatus.CANCELLED);
        }
        throw new RuntimeException("Ticket not found or access denied");
    }

    // Проверить, есть ли у меня билет на конкретную выставку
    @GetMapping("/check/{exhibitionId}")
    @ResponseStatus(HttpStatus.OK)
    public boolean checkTicketForExhibition(@PathVariable Long exhibitionId) {
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not authenticated");
        }

        return ticketService.existsByUserIdAndExhibitionId(currentUserId, exhibitionId);
    }

    // Получить билеты по статусу для текущего пользователя
    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    public List<TicketResponse> getMyTicketsByStatus(@PathVariable TicketStatus status) {
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not authenticated");
        }

        return ticketService.getTicketsByUserId(currentUserId).stream()
                .filter(ticket -> ticket.status() == status)
                .collect(java.util.stream.Collectors.toList());
    }
}