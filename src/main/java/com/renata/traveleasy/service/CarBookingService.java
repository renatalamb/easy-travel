package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.CarBookingRequestDto;
import com.renata.traveleasy.dto.CarOfferDto;
import com.renata.traveleasy.dto.CarSearchResponseDto;
import com.renata.traveleasy.entity.Booking;
import com.renata.traveleasy.entity.CarBooking;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.repository.CarBookingRepository;
import com.renata.traveleasy.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CarBookingService {

    private final CarBookingRepository carBookingRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public CarBookingService(CarBookingRepository carBookingRepository, EmailService emailService, UserRepository userRepository) {
        this.carBookingRepository = carBookingRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    public CarSearchResponseDto searchCarOffers(String pickUpLocationCode, String pickUpDate, String dropOffDate, String dropOffLocationCode, String pickUpTime, String dropOffTime) {
        System.out.println("AVISO: Pesquisa de carros simulada para a localização: " + pickUpLocationCode);

        CarOfferDto offer1 = new CarOfferDto("CAR_OFFER_123", "Renault Clio", "Economy", new BigDecimal("55.50"), "EUR");
        CarOfferDto offer2 = new CarOfferDto("CAR_OFFER_456", "Peugeot 2008", "SUV", new BigDecimal("85.00"), "EUR");
        CarOfferDto offer3 = new CarOfferDto("CAR_OFFER_789", "Mercedes A-Class", "Premium", new BigDecimal("120.75"), "EUR");
        CarOfferDto offer4 = new CarOfferDto("CAR_OFFER_101", "Fiat 500", "Mini", new BigDecimal("45.00"), "EUR");
        CarOfferDto offer5 = new CarOfferDto("CAR_OFFER_112", "BMW 3 Series", "Luxury", new BigDecimal("150.00"), "EUR");

        return new CarSearchResponseDto(List.of(offer1, offer2, offer3, offer4, offer5));
    }

    @Transactional
    public String bookCar(CarBookingRequestDto bookingDto, Long userId) {
        System.out.println("AVISO: Reserva de carro simulada para a oferta: " + bookingDto.getOfferId());

        CarBooking newCarBooking = new CarBooking();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado para a reserva."));
        newCarBooking.setStatus(Booking.BookingStatus.CONFIRMED);
        newCarBooking.setUser(user);
        newCarBooking.setBookingDate(LocalDateTime.now());
        newCarBooking.setType(Booking.BookingType.CAR);
        newCarBooking.setCarOfferId(bookingDto.getOfferId());
        newCarBooking.setCarType(bookingDto.getCarType());
        newCarBooking.setPickUpLocation(bookingDto.getPickUpLocation());
        newCarBooking.setDropOffLocation(bookingDto.getDropOffLocation());
        newCarBooking.setPickUpDate(bookingDto.getPickUpDate());
        newCarBooking.setDropOffDate(bookingDto.getDropOffDate());
        newCarBooking.setTotalPrice(bookingDto.getTotalPrice());
        newCarBooking.setCurrency(bookingDto.getCurrency());

        String bookingReference = "CAR-REF-" + System.currentTimeMillis();
        newCarBooking.setBookingReferenceApi(bookingReference);

        CarBooking savedBooking = carBookingRepository.save(newCarBooking);

        emailService.sendBookingConfirmationEmail(savedBooking.getUser().getEmail(), savedBooking);
        System.out.println("Reserva de carro guardada na base de dados. Referência: " + bookingReference);

        return "{\"data\": {\"type\": \"car-booking\", \"id\": \"SIMULATED-" + UUID.randomUUID().toString() + "\", \"confirmationNumber\": \"" + bookingReference + "\"}}";
    }
}