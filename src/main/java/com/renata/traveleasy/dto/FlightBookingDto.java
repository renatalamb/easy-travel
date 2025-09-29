package com.renata.traveleasy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightBookingDto {
    private String flightId;

    @NotEmpty
    @Valid
    private List<PassengerDto> passengers;
}