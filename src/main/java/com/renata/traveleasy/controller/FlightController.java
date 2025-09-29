package com.renata.traveleasy.controller;

import com.renata.traveleasy.dto.FlightOfferDto;
import com.renata.traveleasy.dto.FlightSegment;
import com.renata.traveleasy.dto.FlightBookingDto;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.service.FlightService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    // RF002 - Endpoint for searching flights
    @GetMapping("/search")
    public ResponseEntity<List<FlightOfferDto>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam String departureDate,
            @RequestParam(required = false) String returnDate,
            @RequestParam(required = false, defaultValue = "1") int adults,
            @RequestParam(required = false, defaultValue = "ECONOMY") String travelClass
    ) {
        List<FlightOfferDto> flights = flightService.searchFlights(origin, destination, departureDate, returnDate, adults);

        if (flights.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(flights);
    }

    // Endpoint to book a flight
    @PostMapping("/book")
    public ResponseEntity<String> bookFlight(
            @RequestBody FlightBookingDto bookingDto,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = (User) userDetails;

        String bookingResult = flightService.bookFlight(bookingDto, user.getId());

        if (bookingResult.contains("\"error\"")) {
            return new ResponseEntity<>(bookingResult, HttpStatus.BAD_REQUEST);
        }

        return ResponseEntity.ok(bookingResult);
    }
}