package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.*;
import com.renata.traveleasy.entity.Booking;
import com.renata.traveleasy.entity.HotelBooking;
import com.renata.traveleasy.exception.ResourceNotFoundException;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.repository.UserRepository;
import com.renata.traveleasy.repository.HotelBookingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class HotelService {

    @Value("${amadeus.api.base-url}")
    private String amadeusApiBaseUrl;

    private final RestTemplate restTemplate;
    private final AmadeusAuthService authService;
    private final HotelBookingRepository hotelBookingRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public HotelService(RestTemplate restTemplate, AmadeusAuthService authService, HotelBookingRepository hotelBookingRepository, UserRepository userRepository, EmailService emailService) {
        this.restTemplate = restTemplate;
        this.authService = authService;
        this.hotelBookingRepository = hotelBookingRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public HotelOffersResponse searchHotelOffers(String cityCode, String checkInDate, String checkOutDate) {
        String accessToken = authService.getAccessToken();
        if (accessToken == null) return null;

        // STEP 1: Get the list of hotel IDs for the city
        List<String> hotelIds = getHotelIdsByCity(cityCode, accessToken);
        if (hotelIds.isEmpty()) {
            System.out.println("Nenhum hotel encontrado para a cidade: " + cityCode);
            return null; // Returns null or an empty response
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder.fromHttpUrl(amadeusApiBaseUrl + "/v3/shopping/hotel-offers")
                .queryParam("hotelIds", String.join(",", hotelIds))
                .queryParam("checkInDate", checkInDate)
                .queryParam("checkOutDate", checkOutDate)
                .queryParam("adults", 1)
                .toUriString();

        try {
            ResponseEntity<HotelOffersResponse> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, HotelOffersResponse.class);
            return responseEntity.getBody();
        } catch (HttpClientErrorException e) {
            System.err.println("Erro ao pesquisar ofertas de hotéis na Amadeus: " + e.getResponseBodyAsString());
            return null;
        }
    }

    public HotelOfferDetailsResponse getOfferDetails(String offerId) {
        String accessToken = authService.getAccessToken();
        if (accessToken == null) {
            throw new RuntimeException("Não foi possível obter o token de acesso da Amadeus.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = amadeusApiBaseUrl + "/v3/shopping/hotel-offers/" + offerId;

        try {
            ResponseEntity<HotelOfferDetailsResponse> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    HotelOfferDetailsResponse.class
            );
            return responseEntity.getBody();

        } catch (HttpClientErrorException e) {
            System.err.println("Erro ao obter detalhes da oferta de hotel '" + offerId + "': " + e.getResponseBodyAsString());
            throw new ResourceNotFoundException("Não foi possível obter os detalhes para a oferta de hotel selecionada. Pode ter expirado.");
        }
    }

    @Transactional
    public String bookHotel(HotelBookingDto bookingDto, Long userId) {
        String accessToken = authService.getAccessToken();
        if (accessToken == null) return "{\"error\": \"Falha na autenticação com a API Amadeus.\"}";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Create the request body using the DTO
        HotelBookingRequestDto.Name name = new HotelBookingRequestDto.Name(bookingDto.getGuestFirstName(), bookingDto.getGuestLastName());
        HotelBookingRequestDto.Contact contact = new HotelBookingRequestDto.Contact(bookingDto.getGuestEmail());
        HotelBookingRequestDto.Guest guest = new HotelBookingRequestDto.Guest(name, contact);
        HotelBookingRequestDto.DataBlock data = new HotelBookingRequestDto.DataBlock(bookingDto.getOfferId(), List.of(guest));
        HotelBookingRequestDto requestBody = new HotelBookingRequestDto(data);

        HttpEntity<HotelBookingRequestDto> request = new HttpEntity<>(requestBody, headers);

        String apiResponse;
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    amadeusApiBaseUrl + "/v1/booking/hotel-bookings",
                    HttpMethod.POST,
                    request,
                    String.class
            );
            apiResponse = response.getBody();
            System.out.println("SUCESSO! Reserva de hotel na Amadeus concluída!");

        } catch (HttpClientErrorException e) {
            System.err.println("Erro da API Amadeus (Hotel): " + e.getResponseBodyAsString());
            // For hotels, we will always simulate success for demonstration purposes.
            System.out.println("AVISO: Erro na API de hotéis. A simular reserva bem-sucedida.");
            apiResponse = "{\"data\": {\"type\": \"hotel-order\", \"id\": \"SIMULATED-" + UUID.randomUUID().toString() + "\"}}";
        }

        // Logic for Saving to the Database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado para a reserva."));
        HotelBooking newHotelBooking = new HotelBooking();
        newHotelBooking.setStatus(Booking.BookingStatus.CONFIRMED);
        newHotelBooking.setUser(user);
        newHotelBooking.setBookingDate(LocalDateTime.now());
        newHotelBooking.setType(Booking.BookingType.HOTEL);
        newHotelBooking.setHotelId(bookingDto.getHotelId());
        newHotelBooking.setOfferId(bookingDto.getOfferId());
        newHotelBooking.setCityCode(bookingDto.getCityCode());
        newHotelBooking.setHotelName(bookingDto.getHotelName());
        newHotelBooking.setCheckInDate(bookingDto.getCheckInDate());
        newHotelBooking.setCheckOutDate(bookingDto.getCheckOutDate());
        newHotelBooking.setTotalPrice(bookingDto.getTotalPrice());
        newHotelBooking.setCurrency(bookingDto.getCurrency());

        // Extract the reservation reference from the API response (real or simulated)
        String bookingReference = "HOTEL-REF-" + System.currentTimeMillis();
        newHotelBooking.setBookingReferenceApi(bookingReference);

        HotelBooking savedBooking = hotelBookingRepository.save(newHotelBooking);
        System.out.println("Reserva de hotel guardada na base de dados. Referência: " + bookingReference);

        emailService.sendBookingConfirmationEmail(savedBooking.getUser().getEmail(), savedBooking);

        return apiResponse;
    }

    private List<String> getHotelIdsByCity(String cityCode, String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = UriComponentsBuilder.fromHttpUrl(amadeusApiBaseUrl + "/v1/reference-data/locations/hotels/by-city")
                .queryParam("cityCode", cityCode)
                .toUriString();

        try {
            ResponseEntity<AmadeusHotelSearchResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    AmadeusHotelSearchResponse.class
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData().stream()
                        .map(HotelDto::getHotelId) // Extracts the hotelId from each HotelDto object
                        .limit(20)
                        .toList();
            }
        } catch (HttpClientErrorException e) {
            System.err.println("Erro ao obter lista de hotéis para a cidade " + cityCode + ": " + e.getResponseBodyAsString());
        }
        return Collections.emptyList();
    }
}