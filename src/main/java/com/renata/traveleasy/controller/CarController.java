package com.renata.traveleasy.controller;

import com.renata.traveleasy.dto.CarBookingRequestDto;
import com.renata.traveleasy.dto.CarSearchResponseDto;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.service.CarBookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarBookingService carBookingService;

    public CarController(CarBookingService carBookingService) {
        this.carBookingService = carBookingService;
    }

    // Public endpoint for REAL car search
    @GetMapping("/offers")
    public ResponseEntity<CarSearchResponseDto> searchCarOffers(
            @RequestParam String pickUpLocationCode,
            @RequestParam String pickUpDate,
            @RequestParam String dropOffDate,
            @RequestParam String pickUpTime,
            @RequestParam String dropOffTime,
            @RequestParam(required = false) String dropOffLocationCode) {

        CarSearchResponseDto response = carBookingService.searchCarOffers(
                pickUpLocationCode,
                pickUpDate,
                dropOffDate,
                dropOffLocationCode,
                pickUpTime,
                dropOffTime
        );

        return ResponseEntity.ok(response);
    }

    // Secured endpoint for SIMULATED car booking
    @PostMapping("/book")
    public ResponseEntity<String> bookCar(
            @RequestBody CarBookingRequestDto bookingRequest,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = (User) userDetails;
        String response = carBookingService.bookCar(bookingRequest, user.getId());
        return ResponseEntity.ok(response);
    }
}