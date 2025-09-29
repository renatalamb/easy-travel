package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HotelOffer {
    private String type;
    private Hotel hotel;
    @JsonProperty("available")
    private boolean isAvailable;
    private List<Offer> offers;
}