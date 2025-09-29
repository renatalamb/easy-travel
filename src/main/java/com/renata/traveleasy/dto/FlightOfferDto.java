package com.renata.traveleasy.dto;

import lombok.Data;
import java.util.List;

@Data
public class FlightOfferDto {
    private String id;
    private double price;
    private List<FlightSegment> outboundJourney;
    private List<FlightSegment> returnJourney;
}