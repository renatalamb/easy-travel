package com.renata.traveleasy.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FlightSegment {

    private String id;
    private String flightNumber;
    private String origin; // Airport code (e.g., LIS)
    private String destination; // Airport code (e.g., OPO)
    private String airline; // Airline name or code
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double price;
    private int availableSeats;
    private int numberOfStops;
}