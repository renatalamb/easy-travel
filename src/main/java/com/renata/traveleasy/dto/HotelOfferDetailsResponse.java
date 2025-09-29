package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HotelOfferDetailsResponse {
    private OfferData data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OfferData {
        private String type;
        private Hotel hotel;
        private boolean available;
        private List<Offer> offers;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Hotel {
        private String name;
        private String hotelId;
        private AddressDto address;

        private List<String> amenities;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Offer {
        private String id;
        private Price price;
        private Room room;
        private Description description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Room {
        private String type;
        private TypeEstimated typeEstimated;
        private Description description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TypeEstimated {
        private String category;
        private int beds;
        private String bedType;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Description {
        private String text;
    }
}