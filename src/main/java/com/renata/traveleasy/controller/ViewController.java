package com.renata.traveleasy.controller;

import com.renata.traveleasy.dto.*;
import com.renata.traveleasy.entity.Booking;
import com.renata.traveleasy.entity.CarBooking;
import com.renata.traveleasy.entity.FlightBooking;
import com.renata.traveleasy.entity.HotelBooking;
import com.renata.traveleasy.exception.ResourceNotFoundException;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.repository.BookingRepository;
import com.renata.traveleasy.repository.UserRepository;
import com.renata.traveleasy.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ViewController {

    // Inject the services we need for research
    private final FlightService flightService;
    private final HotelService hotelService;
    private final CarBookingService carBookingService;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FlightOfferCache flightOfferCache;
    private final HotelOfferCache hotelOfferCache;
    private final CarOfferCache carOfferCache;

    public ViewController(FlightService flightService,
                          HotelService hotelService,
                          CarBookingService carBookingService,
                          UserService userService,
                          BookingRepository bookingRepository,
                          UserRepository userRepository,
                          FlightOfferCache flightOfferCache,
                          HotelOfferCache hotelOfferCache,
                          CarOfferCache carOfferCache) {
        this.flightService = flightService;
        this.hotelService = hotelService;
        this.carBookingService = carBookingService;
        this.userService = userService;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.flightOfferCache = flightOfferCache;
        this.hotelOfferCache = hotelOfferCache;
        this.carOfferCache = carOfferCache;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("userDto", new UserDTO());
        return "register";
    }

    @PostMapping("/register-form")
    public String registerUserFromForm(@Valid UserDTO userDTO,
                                       BindingResult bindingResult,
                                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            // If there are errors, return to the registration page.
            // Thymeleaf will automatically display the errors we found.
            return "register";
        }

        try {
            userService.registerUser(userDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Registo concluído com sucesso! Por favor, faça o login.");
            return "redirect:/login";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/profile")
    public String showProfilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        // Get the email address of the authenticated user
        String userEmail = userDetails.getUsername();

        // Retrieve the complete user object from the database
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        // 1. Add user data to the template
        model.addAttribute("user", user);

        // 2. Fetch active reservations (Confirmed)
        List<Booking> activeBookings = bookingRepository.findByUserIdAndStatus(user.getId(), Booking.BookingStatus.CONFIRMED);
        model.addAttribute("activeBookings", activeBookings);

        // 3. Retrieve the reservation history (Canceled)
        List<Booking> canceledBookings = bookingRepository.findByUserIdAndStatus(user.getId(), Booking.BookingStatus.CANCELED);
        model.addAttribute("canceledBookings", canceledBookings);

        return "profile";
    }

    // NOVO MÉTODO: Lidar com a pesquisa de voos do formulário
    @GetMapping("/search-flights")
    public String searchFlights(@RequestParam String origin,
                                @RequestParam String destination,
                                @RequestParam String departureDate,
                                @RequestParam int adults,
                                @RequestParam(required = false) String returnDate,
                                Model model) {
        List<FlightOfferDto> flights = flightService.searchFlights(origin, destination, departureDate, returnDate, adults);
        model.addAttribute("flights", flights);
        model.addAttribute("adults", adults);
        return "flight-results";
    }

    @GetMapping("/flight-details")
    public String showFlightDetails(@RequestParam String flightId,
                                    @RequestParam int adults,
                                    Model model) {
        // Search for the complete flight offer in the cache we saved during the search
        AmadeusFlightOffer offer = flightOfferCache.getOffer(flightId)
                .orElseThrow(() -> new RuntimeException("Oferta de voo não encontrada ou expirada."));

        model.addAttribute("flightOffer", offer);
        model.addAttribute("adults", adults);
        return "flight-details";
    }

    @GetMapping("/search-hotels")
    public String searchHotels(@RequestParam String cityCode,
                               @RequestParam String checkInDate,
                               @RequestParam String checkOutDate,
                               Model model) {
        HotelOffersResponse offers = hotelService.searchHotelOffers(cityCode, checkInDate, checkOutDate);

        if (offers != null && offers.getData() != null) {
            offers.getData().forEach(hotelOffer -> {
                if (hotelOffer.getOffers() != null && !hotelOffer.getOffers().isEmpty()) {
                    String offerId = hotelOffer.getOffers().get(0).getId();
                    hotelOfferCache.cacheOffer(offerId, hotelOffer);
                }
            });
        }

        model.addAttribute("hotelOffers", offers);

        model.addAttribute("checkInDate", checkInDate);
        model.addAttribute("checkOutDate", checkOutDate);

        return "hotel-results";
    }

    @GetMapping("/hotel-details")
    public String showHotelDetails(@RequestParam String offerId,
                                   @RequestParam String checkInDate,
                                   @RequestParam String checkOutDate,
                                   Model model) {

        HotelOfferDetailsResponse offerDetails = hotelService.getOfferDetails(offerId);

        model.addAttribute("offerDetails", offerDetails.getData());

        model.addAttribute("checkInDate", checkInDate);
        model.addAttribute("checkOutDate", checkOutDate);

        return "hotel-details";
    }

    @GetMapping("/hotel-payment")
    public String showHotelPaymentPage(@RequestParam String offerId,
                                       @RequestParam String checkInDate,
                                       @RequestParam String checkOutDate,
                                       Model model,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";

        HotelOffer offer = hotelOfferCache.getOffer(offerId)
                .orElseThrow(() -> new RuntimeException("Oferta de hotel não encontrada ou expirada."));

        HotelBookingDto bookingDto = new HotelBookingDto();
        bookingDto.setHotelId(offer.getHotel().getHotelId());
        bookingDto.setHotelName(offer.getHotel().getName());
        bookingDto.setOfferId(offer.getOffers().get(0).getId());
        bookingDto.setTotalPrice(new java.math.BigDecimal(offer.getOffers().get(0).getPrice().getTotal()));
        bookingDto.setCurrency(offer.getOffers().get(0).getPrice().getCurrency());
        bookingDto.setCheckInDate(checkInDate);
        bookingDto.setCheckOutDate(checkOutDate);

        User user = (User) userDetails;
        bookingDto.setGuestEmail(user.getEmail());

        String[] nameParts = user.getFullName().split(" ", 2);
        bookingDto.setGuestFirstName(nameParts[0]);
        if (nameParts.length > 1) {
            bookingDto.setGuestLastName(nameParts[1]);
        }

        model.addAttribute("bookingDto", bookingDto);
        model.addAttribute("offer", offer);
        return "hotel-payment";
    }

    @PostMapping("/book-hotel")
    public String processHotelBooking(@Valid HotelBookingDto bookingDto,
                                      BindingResult bindingResult,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes,
                                      Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            HotelOffer offer = hotelOfferCache.getOffer(bookingDto.getOfferId())
                    .orElseThrow(() -> new RuntimeException("Oferta de hotel expirada."));
            model.addAttribute("offer", offer);
            return "hotel-payment";
        }

        User user = (User) userDetails;

        String bookingResult = hotelService.bookHotel(bookingDto, user.getId());

        if (bookingResult != null && bookingResult.contains("\"error\"")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ocorreu um erro na reserva: " + bookingResult);
            return "redirect:/hotel-payment?offerId=" + bookingDto.getOfferId();
        }

        redirectAttributes.addFlashAttribute("successMessage", "A sua reserva de hotel foi concluída com sucesso!");
        return "redirect:/profile";
    }

    @GetMapping("/search-cars")
    public String searchCars(@RequestParam String pickUpLocationCode,
                             @RequestParam String pickUpDate,
                             @RequestParam String dropOffDate,
                             @RequestParam String pickUpTime,
                             @RequestParam String dropOffTime,
                             @RequestParam(required = false) String dropOffLocationCode,
                             Model model) {
        CarSearchResponseDto offers = carBookingService.searchCarOffers(pickUpLocationCode, pickUpDate, dropOffDate, dropOffLocationCode, pickUpTime, dropOffTime);

        // Logic for storing simulated results in the cache
        if (offers != null && offers.getOffers() != null) {
            offers.getOffers().forEach(carOfferCache::cacheOffer);
        }

        model.addAttribute("carOffers", offers);

        model.addAttribute("pickUpLocationCode", pickUpLocationCode);
        model.addAttribute("dropOffLocationCode", dropOffLocationCode);
        model.addAttribute("pickUpDate", pickUpDate);
        model.addAttribute("dropOffDate", dropOffDate);

        return "car-results";
    }

    @GetMapping("/car-details")
    public String showCarDetails(@RequestParam String offerId, Model model,
                                 @RequestParam String pickUpLocationCode,
                                 @RequestParam String dropOffLocationCode,
                                 @RequestParam String pickUpDate,
                                 @RequestParam String dropOffDate) {
        CarOfferDto offer = carOfferCache.getOffer(offerId)
                .orElseThrow(() -> new RuntimeException("Oferta de carro não encontrada ou expirada."));
        model.addAttribute("offer", offer);

        // Add the parameters to the template to be used in the next link
        model.addAttribute("pickUpLocationCode", pickUpLocationCode);
        model.addAttribute("dropOffLocationCode", dropOffLocationCode);
        model.addAttribute("pickUpDate", pickUpDate);
        model.addAttribute("dropOffDate", dropOffDate);

        return "car-details";
    }

    @GetMapping("/car-payment")
    public String showCarPaymentPage(@RequestParam String offerId, Model model,
                                     @RequestParam String pickUpLocationCode,
                                     @RequestParam String dropOffLocationCode,
                                     @RequestParam String pickUpDate,
                                     @RequestParam String dropOffDate) {
        CarOfferDto offer = carOfferCache.getOffer(offerId)
                .orElseThrow(() -> new RuntimeException("Oferta de carro não encontrada ou expirada."));

        // Prepares the DTO for the form
        CarBookingRequestDto bookingDto = new CarBookingRequestDto();
        bookingDto.setOfferId(offer.getOfferId());
        bookingDto.setCarType(offer.getCarType());
        bookingDto.setTotalPrice(offer.getTotalCost());
        bookingDto.setCurrency(offer.getCurrency());

        bookingDto.setPickUpLocation(pickUpLocationCode);
        bookingDto.setDropOffLocation(dropOffLocationCode);
        bookingDto.setPickUpDate(pickUpDate);
        bookingDto.setDropOffDate(dropOffDate);

        model.addAttribute("bookingDto", bookingDto);
        model.addAttribute("offer", offer);
        return "car-payment";
    }

    @PostMapping("/book-car")
    public String processCarBooking(@Valid CarBookingRequestDto bookingDto,
                                    BindingResult bindingResult,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            // Reloads the offer data for the page
            CarOfferDto offer = carOfferCache.getOffer(bookingDto.getOfferId())
                    .orElseThrow(() -> new RuntimeException("Oferta de carro expirada."));
            model.addAttribute("offer", offer);
            return "car-payment";
        }

        User user = (User) userDetails;

        carBookingService.bookCar(bookingDto, user.getId());

        redirectAttributes.addFlashAttribute("successMessage", "A sua reserva de carro foi concluída com sucesso!");
        return "redirect:/profile";
    }

    @GetMapping("/flight-payment")
    public String showFlightPaymentPage(@RequestParam String flightId,
                                        @RequestParam int adults,
                                        Model model,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        AmadeusFlightOffer offer = flightOfferCache.getOffer(flightId)
                .orElseThrow(() -> new RuntimeException("Oferta de voo não encontrada ou expirada."));

        model.addAttribute("offer", offer);

        List<PassengerDto> passengers = new ArrayList<>();
        for (int i = 0; i < adults; i++) {
            PassengerDto passengerDto = new PassengerDto();
            if (i == 0 && userDetails != null) {
                User user = (User) userDetails;
                passengerDto.setEmail(user.getEmail());
                String[] nameParts = user.getFullName().split(" ", 2);
                passengerDto.setFirstName(nameParts[0]);
                if (nameParts.length > 1) {
                    passengerDto.setLastName(nameParts[1]);
                }
            }
            passengers.add(passengerDto);
        }

        model.addAttribute("bookingDto", new FlightBookingDto(flightId, passengers));
        return "flight-payment";
    }

    @PostMapping("/book-flight")
    public String processFlightBooking(@Valid FlightBookingDto bookingDto,
                                       BindingResult bindingResult,
                                       @AuthenticationPrincipal UserDetails userDetails,
                                       RedirectAttributes redirectAttributes,
                                       Model model) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            AmadeusFlightOffer offer = flightOfferCache.getOffer(bookingDto.getFlightId())
                    .orElseThrow(() -> new RuntimeException("Oferta de voo expirada."));
            model.addAttribute("offer", offer);
            return "flight-payment";
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilizador autenticado não encontrado na base de dados."));

        String bookingResult = flightService.bookFlight(bookingDto, user.getId());

        // ERROR CHECKING LOGIC
        if (bookingResult != null && bookingResult.contains("\"error\"")) {
            String errorMessage = "Ocorreu um erro na reserva. Detalhe da API: " + bookingResult;
            try {
                errorMessage = bookingResult.split("\"error\":\"")[1].split("\"")[0];
            } catch (Exception e) {
                // Ignore if unable to parse, use the complete message
            }

            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            redirectAttributes.addFlashAttribute("offer", flightOfferCache.getOffer(bookingDto.getFlightId()).orElse(null));
            redirectAttributes.addFlashAttribute("bookingDto", bookingDto);

            int adults = bookingDto.getPassengers().size();
            return "redirect:/flight-payment?flightId=" + bookingDto.getFlightId();
        }

        redirectAttributes.addFlashAttribute("successMessage", "A sua reserva foi concluída com sucesso!");
        return "redirect:/profile";
    }

    @GetMapping("/booking-details/{id}")
    public String showBookingDetails(@PathVariable("id") Long bookingId, Model model) {
        // 1. Retrieve the reservation by ID. JPA returns the correct class (Flight, Hotel, or CarBooking).
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com o id: " + bookingId));

        // 2. Checks the reservation type and redirects to the correct details page
        if (booking instanceof FlightBooking flightBooking) {
            model.addAttribute("booking", flightBooking);
            return "booking-details-flight";
        } else if (booking instanceof HotelBooking hotelBooking) {
            model.addAttribute("booking", hotelBooking);
            return "booking-details-hotel";
        } else if (booking instanceof CarBooking carBooking) {
            model.addAttribute("booking", carBooking);
            return "booking-details-car";
        }

        return "redirect:/profile";
    }
}