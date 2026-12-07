package com.foodapp.reservation.controller;

import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.common.exception.UnauthorizedException;
import com.foodapp.common.service.ZaikaEmailService;
import com.foodapp.reservation.entity.TableReservation;
import com.foodapp.reservation.repository.TableReservationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final TableReservationRepository reservationRepo;
    private final UserRepository userRepo;
    private final ZaikaEmailService emailService;

    public ReservationController(
            TableReservationRepository reservationRepo,
            UserRepository userRepo,
            ZaikaEmailService emailService
    ) {
        this.reservationRepo = reservationRepo;
        this.userRepo = userRepo;
        this.emailService = emailService;
    }

    public record CreateReservationRequest(
            @NotBlank String location,
            @NotBlank String guests,
            @NotBlank String date,
            @NotBlank String time
    ) {}

    @PostMapping
    public ResponseEntity<ApiResponse<TableReservation>> bookTable(
            @Valid @RequestBody CreateReservationRequest req,
            Authentication auth
    ) {
        User user = requireUser(auth);
        TableReservation tr = new TableReservation();
        tr.setUserId(user.getId());
        tr.setCustomerName(user.getFullName());
        tr.setCustomerEmail(user.getEmail());
        tr.setLocation(req.location().trim());
        tr.setGuests(req.guests().trim());
        tr.setReservationDate(req.date().trim());
        tr.setReservationTime(req.time().trim());
        tr.setStatus("CONFIRMED");
        tr = reservationRepo.save(tr);

        emailService.sendSecurityAlert(
                user.getEmail(),
                "Table Reservation Confirmed — Zaika",
                String.format("Hi %s, your table for %s at %s on %s at %s is confirmed. We look forward to hosting you!",
                        user.getFullName(), tr.getGuests(), tr.getLocation(), tr.getReservationDate(), tr.getReservationTime())
        );

        return ResponseEntity.ok(ApiResponse.success(200, "Table reserved! Confirmation email sent.", tr));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<TableReservation>>> myReservations(Authentication auth) {
        User user = requireUser(auth);
        return ResponseEntity.ok(ApiResponse.success(200, "Reservations loaded.",
                reservationRepo.findByUserIdOrderByCreatedAtDesc(user.getId())));
    }

    @GetMapping("/manage")
    @PreAuthorize("hasAnyRole('ADMIN', 'COOK')")
    public ResponseEntity<ApiResponse<List<TableReservation>>> allReservations() {
        return ResponseEntity.ok(ApiResponse.success(200, "All reservations loaded.",
                reservationRepo.findAllByOrderByCreatedAtDesc()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COOK')")
    public ResponseEntity<ApiResponse<TableReservation>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        TableReservation tr = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found."));
        String nextStatus = body.getOrDefault("status", "CONFIRMED").toUpperCase();
        tr.setStatus(nextStatus);
        tr = reservationRepo.save(tr);

        if ("CONFIRMED".equals(nextStatus)) {
            emailService.sendSecurityAlert(
                    tr.getCustomerEmail(),
                    "Table Reservation Confirmed — Zaika",
                    String.format("Hi %s, your table for %s at %s on %s at %s is confirmed.",
                            tr.getCustomerName(), tr.getGuests(), tr.getLocation(), tr.getReservationDate(), tr.getReservationTime())
            );
        }
        return ResponseEntity.ok(ApiResponse.success(200, "Reservation updated.", tr));
    }

    private User requireUser(Authentication auth) {
        if (auth == null || auth.getName() == null) throw new UnauthorizedException("Please sign in to book a table.");
        return userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("User not found."));
    }
}
