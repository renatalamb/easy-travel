package com.renata.traveleasy.controller;

import com.renata.traveleasy.entity.Booking;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.repository.BookingRepository;
import com.renata.traveleasy.service.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.renata.traveleasy.exception.ResourceNotFoundException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@RestController

public class BookingController {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public BookingController(BookingRepository bookingRepository, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    // RF008. 01: Endpoint for the user to see their history of all reservations.
    @GetMapping("/my-bookings")
    public ResponseEntity<List<Booking>> getUserBookings(@AuthenticationPrincipal UserDetails userDetails) {
        User user = (User) userDetails;
        List<Booking> bookings = bookingRepository.findByUserIdAndStatus(user.getId(), Booking.BookingStatus.CONFIRMED);
        return ResponseEntity.ok(bookings);
    }


    // RF008.03: Endpoint to cancel a reservation.
    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User currentUser = (User) userDetails;
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // SOFT DELETE LOGIC
        booking.setStatus(Booking.BookingStatus.CANCELED); // 1. Change the status
        bookingRepository.save(booking);                   // 2. Saving the change (UPDATE in SQL)
        // END OF LOGIC

        // Send cancellation email
        emailService.sendCancellationEmail(currentUser.getEmail(), booking);

        return ResponseEntity.ok().build();
    }

    @Controller
    public static class BookingViewActions {

        private final BookingRepository bookingRepository;
        private final EmailService emailService;

        public BookingViewActions(BookingRepository bookingRepository, EmailService emailService) {
            this.bookingRepository = bookingRepository;
            this.emailService = emailService;
        }

        @PostMapping("/bookings/{bookingId}/cancel-form")
        public String cancelBookingFromForm(@PathVariable Long bookingId,
                                            @AuthenticationPrincipal UserDetails userDetails,
                                            RedirectAttributes redirectAttributes) {
            User currentUser = (User) userDetails;
            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

            if (!booking.getUser().getId().equals(currentUser.getId())) {
                return "redirect:/profile";
            }

            booking.setStatus(Booking.BookingStatus.CANCELED);
            bookingRepository.save(booking);

            emailService.sendCancellationEmail(currentUser.getEmail(), booking);

            redirectAttributes.addFlashAttribute("successMessage", "Reserva " + booking.getBookingReferenceApi() + " cancelada com sucesso.");
            return "redirect:/profile";
        }
    }
}