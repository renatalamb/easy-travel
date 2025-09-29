package com.renata.traveleasy.controller;

import com.renata.traveleasy.dto.HotelBookingDto;
import com.renata.traveleasy.dto.HotelOffersResponse;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.service.HotelService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // Endpoint to search for hotels
    @GetMapping("/search")
    public ResponseEntity<HotelOffersResponse> searchOffers(
            @RequestParam String cityCode,
            @RequestParam String checkInDate,
            @RequestParam String checkOutDate) {

        HotelOffersResponse offers = hotelService.searchHotelOffers(cityCode, checkInDate, checkOutDate);

        if (offers == null || offers.getData() == null || offers.getData().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(offers);
    }

    // Endpoint for booking a hotel
    @PostMapping("/book")
    public ResponseEntity<String> bookHotel(
            @RequestBody HotelBookingDto bookingDto,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = (User) userDetails;
        Long userId = user.getId();

        String result = hotelService.bookHotel(bookingDto, userId);

        if (result.contains("error")) {
            return ResponseEntity.status(500).body(result);
        }
        return ResponseEntity.ok(result);
    }
}