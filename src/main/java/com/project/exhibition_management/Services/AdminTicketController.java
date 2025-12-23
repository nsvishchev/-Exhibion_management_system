package com.project.exhibition_management.Controller.Admin;

import com.project.exhibition_management.DTO.Ticket.TicketAdminResponse;
import com.project.exhibition_management.DTO.Ticket.TicketRequest;
import com.project.exhibition_management.DTO.Ticket.TicketResponse;
import com.project.exhibition_management.DTO.Ticket.TicketUpdateRequest;
import com.project.exhibition_management.Entity.TicketStatus;
import com.project.exhibition_management.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Validated
@RequestMapping("/api/admin/tickets")
@PreAuthorize("hasRole('ADMIN')")
public class AdminTicketController {

    @Autowired
    private TicketService ticketService;

    // Получить все билеты с полной информацией
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<TicketAdminResponse> getAllTickets() {
        return ticketService.getAllTicketsAdmin();
    }

    // Создать билет (админ может создать для любого пользователя)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketAdminResponse createTicket(@Valid @RequestBody TicketRequest request) {
        TicketResponse createdTicket = ticketService.createTicket(request);
        return ticketService.getTicketByIdAdmin(createdTicket.id())
                .orElseThrow(() -> new RuntimeException("Ticket not found after creation"));
    }

    // Получить билет по ID с полной информацией
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<TicketAdminResponse> getTicketById(@PathVariable Long id) {
        return ticketService.getTicketByIdAdmin(id);
    }

    // Получить билеты пользователя
    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public List<TicketResponse> getTicketsByUserId(@PathVariable Long userId) {
        return ticketService.getTicketsByUserId(userId);
    }

    // Получить билеты на выставку
    @GetMapping("/exhibition/{exhibitionId}")
    @ResponseStatus(HttpStatus.OK)
    public List<TicketResponse> getTicketsByExhibitionId(@PathVariable Long exhibitionId) {
        return ticketService.getTicketsByExhibitionId(exhibitionId);
    }

    // Получить билеты по статусу
    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    public List<TicketResponse> getTicketsByStatus(@PathVariable TicketStatus status) {
        return ticketService.getTicketsByStatus(status);
    }

    // Обновить любой билет
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TicketAdminResponse updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody TicketUpdateRequest request
    ) {
        ticketService.updateTicket(id, request);
        return ticketService.getTicketByIdAdmin(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    // Изменить статус билета
    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public TicketAdminResponse updateTicketStatus(
            @PathVariable Long id,
            @RequestParam TicketStatus status
    ) {
        ticketService.updateTicketStatus(id, status);
        return ticketService.getTicketByIdAdmin(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    // Подтвердить билет
    @PatchMapping("/{id}/confirm")
    @ResponseStatus(HttpStatus.OK)
    public TicketAdminResponse confirmTicket(@PathVariable Long id) {
        return updateTicketStatus(id, TicketStatus.CONFIRMED);
    }

    // Отметить билет как использованный
    @PatchMapping("/{id}/use")
    @ResponseStatus(HttpStatus.OK)
    public TicketAdminResponse useTicket(@PathVariable Long id) {
        return updateTicketStatus(id, TicketStatus.USED);
    }

    // Удалить билет
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
    }

    // Получить статистику по билетам
    @GetMapping("/statistics")
    @ResponseStatus(HttpStatus.OK)
    public TicketStatistics getStatistics() {
        List<TicketAdminResponse> allTickets = ticketService.getAllTicketsAdmin();

        long totalTickets = allTickets.size();
        long bookedCount = allTickets.stream()
                .filter(t -> t.status() == TicketStatus.BOOKED)
                .count();
        long confirmedCount = allTickets.stream()
                .filter(t -> t.status() == TicketStatus.CONFIRMED)
                .count();
        long cancelledCount = allTickets.stream()
                .filter(t -> t.status() == TicketStatus.CANCELLED)
                .count();
        long usedCount = allTickets.stream()
                .filter(t -> t.status() == TicketStatus.USED)
                .count();

        return new TicketStatistics(
                totalTickets,
                bookedCount,
                confirmedCount,
                cancelledCount,
                usedCount
        );
    }

    // Статистика по конкретной выставке
    @GetMapping("/statistics/exhibition/{exhibitionId}")
    @ResponseStatus(HttpStatus.OK)
    public ExhibitionTicketStatistics getExhibitionStatistics(@PathVariable Long exhibitionId) {
        List<TicketResponse> exhibitionTickets = ticketService.getTicketsByExhibitionId(exhibitionId);

        long total = exhibitionTickets.size();
        long booked = exhibitionTickets.stream().filter(t -> t.status() == TicketStatus.BOOKED).count();
        long confirmed = exhibitionTickets.stream().filter(t -> t.status() == TicketStatus.CONFIRMED).count();
        long cancelled = exhibitionTickets.stream().filter(t -> t.status() == TicketStatus.CANCELLED).count();
        long used = exhibitionTickets.stream().filter(t -> t.status() == TicketStatus.USED).count();

        return new ExhibitionTicketStatistics(
                exhibitionId,
                total,
                booked,
                confirmed,
                cancelled,
                used
        );
    }

    // DTO для статистики
    public record TicketStatistics(
            long totalTickets,
            long bookedCount,
            long confirmedCount,
            long cancelledCount,
            long usedCount
    ) {}

    public record ExhibitionTicketStatistics(
            Long exhibitionId,
            long totalTickets,
            long bookedCount,
            long confirmedCount,
            long cancelledCount,
            long usedCount
    ) {}
}