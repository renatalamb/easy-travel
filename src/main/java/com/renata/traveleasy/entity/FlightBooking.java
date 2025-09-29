package com.renata.traveleasy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("FLIGHT")
public class FlightBooking extends Booking {

    // This is the specific ID for the flight offer from the API
    @Column(name = "flight_offer_id")
    private String flightOfferId;
    private String origin;
    private String destination;
    private String airline;
    private String flightNumber;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String duration;

    private String returnOrigin;
    private String returnDestination;
    private String returnAirline;
    private String returnFlightNumber;
    private LocalDateTime returnDepartureTime;
    private LocalDateTime returnArrivalTime;
    private String returnDuration;

    @OneToMany(mappedBy = "flightBooking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Passenger> passengers = new ArrayList<>();
}