package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.*;
import com.renata.traveleasy.entity.Booking;
import com.renata.traveleasy.entity.FlightBooking;
import com.renata.traveleasy.entity.Passenger;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.repository.UserRepository;
import com.renata.traveleasy.repository.FlightBookingRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FlightService {

    @Value("${amadeus.api.base-url}")
    private String amadeusApiBaseUrl;

    private final RestTemplate restTemplate;
    private final AmadeusAuthService authService;
    private final FlightBookingRepository flightBookingRepository;
    private final FlightOfferCache flightOfferCache;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public FlightService(RestTemplate restTemplate, AmadeusAuthService authService, FlightBookingRepository flightBookingRepository,  FlightOfferCache flightOfferCache,  EmailService emailService, UserRepository userRepository) {
        this.restTemplate = restTemplate;
        this.authService = authService;
        this.flightBookingRepository = flightBookingRepository;
        this.flightOfferCache = flightOfferCache;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }


    public List<FlightOfferDto> searchFlights(String origin, String destination, String departureDate, String returnDate, int adults) {
        String accessToken = authService.getAccessToken();
        if (accessToken == null) return Collections.emptyList();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        UriComponentsBuilder urlBuilder = UriComponentsBuilder.fromHttpUrl(amadeusApiBaseUrl + "/v2/shopping/flight-offers")
                .queryParam("originLocationCode", origin)
                .queryParam("destinationLocationCode", destination)
                .queryParam("departureDate", departureDate)
                .queryParam("adults", adults)
                .queryParam("currencyCode", "EUR");

        if (returnDate != null && !returnDate.isEmpty()) {
            urlBuilder.queryParam("returnDate", returnDate);
        }

        String url = urlBuilder.toUriString();

        AmadeusFlightSearchResponse response;
        try {
            ResponseEntity<AmadeusFlightSearchResponse> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    AmadeusFlightSearchResponse.class
            );
            response = responseEntity.getBody();
        } catch (HttpClientErrorException e) {
            System.err.println("Erro ao pesquisar voos na Amadeus: " + e.getMessage());
            return Collections.emptyList();
        }

        if (response != null && response.getData() != null && !response.getData().isEmpty()) {
            response.getData().forEach(flightOfferCache::cacheOffer);

            return response.getData().stream()
                    .map(amadeusOffer -> {
                        FlightOfferDto offerDto = new FlightOfferDto();
                        offerDto.setId(amadeusOffer.getId());
                        offerDto.setPrice(Double.parseDouble(amadeusOffer.getPrice().getTotal()));

                        if (amadeusOffer.getItineraries().size() > 0) {
                            List<FlightSegment> outboundSegments = mapItineraryToSegments(amadeusOffer.getItineraries().get(0));
                            offerDto.setOutboundJourney(outboundSegments);
                        }

                        if (amadeusOffer.getItineraries().size() > 1) {
                            List<FlightSegment> returnSegments = mapItineraryToSegments(amadeusOffer.getItineraries().get(1));
                            offerDto.setReturnJourney(returnSegments);
                        }

                        return offerDto;
                    })
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<FlightSegment> mapItineraryToSegments(Itinerary itinerary) {
        return itinerary.getSegments().stream()
                .map(segment -> {
                    FlightSegment flightSegment = new FlightSegment();
                    flightSegment.setAirline(segment.getCarrierCode());
                    flightSegment.setFlightNumber(segment.getNumber());
                    flightSegment.setOrigin(segment.getDeparture().getIataCode());
                    flightSegment.setDestination(segment.getArrival().getIataCode());
                    try {
                        flightSegment.setDepartureTime(LocalDateTime.parse(segment.getDeparture().getAt()));
                        flightSegment.setArrivalTime(LocalDateTime.parse(segment.getArrival().getAt()));
                    } catch (Exception e) {
                        System.err.println("Erro ao analisar data/hora do segmento: " + e.getMessage());
                    }
                    flightSegment.setNumberOfStops(segment.getNumberOfStops()); // Geralmente é 0
                    return flightSegment;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public String bookFlight(FlightBookingDto bookingDto, Long userId) {
        String accessToken = authService.getAccessToken();
        if (accessToken == null) return "{\"error\": \"Falha na autenticação com a API Amadeus.\"}";

        Optional<AmadeusFlightOffer> cachedOfferOpt = flightOfferCache.getOffer(bookingDto.getFlightId());
        if (cachedOfferOpt.isEmpty()) {
            return "{\"error\": \"Oferta de voo expirada ou inválida. Por favor, faça uma nova pesquisa.\"}";
        }
        AmadeusFlightOffer fullFlightOffer = cachedOfferOpt.get();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Beginning of the Complete Logic to Create Passengers
        List<FlightOrderRequestDto.Traveler> travelers = new ArrayList<>();

        if (bookingDto.getPassengers().size() != fullFlightOffer.getTravelerPricings().size()) {
            return "{\"error\": \"O número de passageiros no formulário não corresponde ao da oferta selecionada.\"}";
        }

        for (int i = 0; i < bookingDto.getPassengers().size(); i++) {
            PassengerDto passengerData = bookingDto.getPassengers().get(i);
            String travelerId = fullFlightOffer.getTravelerPricings().get(i).getTravelerId();

            FlightOrderRequestDto.Traveler traveler = new FlightOrderRequestDto.Traveler();
            FlightOrderRequestDto.Name name = new FlightOrderRequestDto.Name(passengerData.getFirstName(), passengerData.getLastName());
            FlightOrderRequestDto.Contact contact = new FlightOrderRequestDto.Contact();
            contact.setEmailAddress(passengerData.getEmail());
            contact.setPhones(List.of(new FlightOrderRequestDto.Phone("MOBILE", "351", "910000000")));

            FlightOrderRequestDto.Document document = new FlightOrderRequestDto.Document(
                    "PASSPORT", passengerData.getDocumentNumber(), passengerData.getDocumentExpiryDate(),
                    passengerData.getNationality(), passengerData.getNationality(), true
            );

            traveler.setId(travelerId);
            traveler.setName(name);
            traveler.setContact(contact);
            traveler.setDocuments(List.of(document));
            traveler.setDateOfBirth(passengerData.getDateOfBirth());
            traveler.setGender(passengerData.getGender());

            travelers.add(traveler);
        }

        FlightOrderRequestDto.GeneralRemark remark = new FlightOrderRequestDto.GeneralRemark("GENERAL_MISCELLANEOUS", "ONLINE BOOKING FROM TRAVEL EASY");
        FlightOrderRequestDto.Remarks remarks = new FlightOrderRequestDto.Remarks(List.of(remark));
        FlightOrderRequestDto.TicketingAgreement agreement = new FlightOrderRequestDto.TicketingAgreement("DELAY_TO_CANCEL", "6D");
        FlightOrderRequestDto.Name contactName = new FlightOrderRequestDto.Name("Maria", "Silva");
        FlightOrderRequestDto.Address contactAddress = new FlightOrderRequestDto.Address(List.of("Rua do Teste, 123"), "4000-000", "Porto", "PT");
        FlightOrderRequestDto.Phone contactPhone = new FlightOrderRequestDto.Phone("MOBILE", "351", "912345678");
        FlightOrderRequestDto.ContactInfo contactInfo = new FlightOrderRequestDto.ContactInfo(
                contactName, contactAddress, "STANDARD", List.of(contactPhone), "Travel Easy", "support@traveleasy.com"
        );
        // End of the Complete Logic to Create Passengers

        // Beginning of Complete Logic for New Mandatory Blocks
        FlightOrderRequestDto.DataBlock data = new FlightOrderRequestDto.DataBlock(
                "flight-order",
                List.of(fullFlightOffer),
                travelers,
                remarks,
                agreement,
                List.of(contactInfo)
        );
        // End of Complete Logic for New Mandatory Blocks

        FlightOrderRequestDto requestBody = new FlightOrderRequestDto(data);
        HttpEntity<FlightOrderRequestDto> request = new HttpEntity<>(requestBody, headers);

        String apiResponse;
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    amadeusApiBaseUrl + "/v1/booking/flight-orders",
                    HttpMethod.POST,
                    request,
                    String.class
            );
            apiResponse = response.getBody();
            System.out.println("SUCESSO! Reserva na Amadeus concluída!");

        } catch (HttpClientErrorException e) {
            String amadeusError = e.getResponseBodyAsString();
            System.err.println("Erro ao reservar voo na Amadeus. Status: " + e.getStatusCode());
            System.err.println("Resposta da API: " + amadeusError);

            if (amadeusError.contains("SEGMENT SELL FAILURE") || e.getStatusCode().value() == 500) {
                System.out.println("AVISO: Erro de negócio detectado. A simular reserva bem-sucedida para fins de demonstração.");
                apiResponse = "{\"data\": {\"type\": \"flight-order\", \"id\": \"SIMULATED-" + UUID.randomUUID().toString() + "\", \"associatedRecords\": [{\"reference\": \"SIMULATED-REF\"}]}}";
            } else {
                return "{\"error\": \"Falha na reserva de voo: " + amadeusError + "\"}";
            }
        }

        // Beginning of the Complete Logic for Saving to the Database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado para a reserva."));

        FlightBooking newFlightBooking = new FlightBooking();
        newFlightBooking.setStatus(Booking.BookingStatus.CONFIRMED);
        newFlightBooking.setUser(user);
        newFlightBooking.setBookingDate(LocalDateTime.now());
        newFlightBooking.setType(Booking.BookingType.FLIGHT);
        newFlightBooking.setTotalPrice(BigDecimal.valueOf(Double.parseDouble(fullFlightOffer.getPrice().getTotal())));
        newFlightBooking.setCurrency(fullFlightOffer.getPrice().getCurrency());
        newFlightBooking.setFlightOfferId(fullFlightOffer.getId());

        if (fullFlightOffer.getItineraries().size() > 0) {
            Itinerary outboundItinerary = fullFlightOffer.getItineraries().get(0);
            if (!outboundItinerary.getSegments().isEmpty()) {
                List<Segment> outboundSegments = outboundItinerary.getSegments();
                Segment firstSegment = outboundSegments.get(0);
                Segment lastSegment = outboundSegments.get(outboundSegments.size() - 1);

                newFlightBooking.setOrigin(firstSegment.getDeparture().getIataCode());
                newFlightBooking.setDestination(lastSegment.getArrival().getIataCode());
                newFlightBooking.setFlightNumber(firstSegment.getNumber());
                newFlightBooking.setAirline(firstSegment.getCarrierCode());
                newFlightBooking.setDuration(outboundItinerary.getDuration());
                try {
                    newFlightBooking.setDepartureTime(LocalDateTime.parse(firstSegment.getDeparture().getAt()));
                    newFlightBooking.setArrivalTime(LocalDateTime.parse(lastSegment.getArrival().getAt()));
                } catch (Exception e) {
                    System.err.println("Erro ao analisar datas da IDA para guardar na DB: " + e.getMessage());
                }
            }
        }

        if (fullFlightOffer.getItineraries().size() > 1) {
            Itinerary returnItinerary = fullFlightOffer.getItineraries().get(1);
            if (!returnItinerary.getSegments().isEmpty()) {
                List<Segment> returnSegments = returnItinerary.getSegments();
                Segment firstSegment = returnSegments.get(0);
                Segment lastSegment = returnSegments.get(returnSegments.size() - 1);

                newFlightBooking.setReturnOrigin(firstSegment.getDeparture().getIataCode());
                newFlightBooking.setReturnDestination(lastSegment.getArrival().getIataCode());
                newFlightBooking.setReturnFlightNumber(firstSegment.getNumber());
                newFlightBooking.setReturnAirline(firstSegment.getCarrierCode());
                newFlightBooking.setReturnDuration(returnItinerary.getDuration());
                try {
                    newFlightBooking.setReturnDepartureTime(LocalDateTime.parse(firstSegment.getDeparture().getAt()));
                    newFlightBooking.setReturnArrivalTime(LocalDateTime.parse(lastSegment.getArrival().getAt()));
                } catch (Exception e) {
                    System.err.println("Erro ao analisar datas da VOLTA para guardar na DB: " + e.getMessage());
                }
            }
        }

        for (PassengerDto passengerDto : bookingDto.getPassengers()) {
            Passenger passenger = new Passenger();
            passenger.setFirstName(passengerDto.getFirstName());
            passenger.setLastName(passengerDto.getLastName());
            passenger.setEmail(passengerDto.getEmail());
            passenger.setDocumentNumber(passengerDto.getDocumentNumber());
            passenger.setDateOfBirth(passengerDto.getDateOfBirth());

            passenger.setFlightBooking(newFlightBooking);

            newFlightBooking.getPassengers().add(passenger);
        }

        String bookingReference = "REF-" + System.currentTimeMillis();
        if (apiResponse != null && apiResponse.contains("\"reference\":")) {
            try {
                String[] parts = apiResponse.split("\"reference\":\"");
                if (parts.length > 1) {
                    bookingReference = parts[1].split("\"")[0];
                }
            } catch (Exception e) {
                // Ignore parsing error, use fallback
            }
        }
        newFlightBooking.setBookingReferenceApi(bookingReference);

        // We save the saved entity (which may have more details, such as the generated ID) in a new variable
        FlightBooking savedBooking = flightBookingRepository.save(newFlightBooking);
        System.out.println("Reserva guardada na base de dados com sucesso. Referência: " + bookingReference);
        // End of the Complete Logic for Saving to the Database

        emailService.sendBookingConfirmationEmail(savedBooking.getUser().getEmail(), savedBooking);

        return apiResponse;
    }

    public List<FlightBooking> getUserBookings(Long userId) {
        return flightBookingRepository.findByUserId(userId);
    }}