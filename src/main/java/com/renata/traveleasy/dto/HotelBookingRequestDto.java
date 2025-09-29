package com.renata.traveleasy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class HotelBookingRequestDto {
    private DataBlock data;

    @Data
    @AllArgsConstructor
    public static class DataBlock {
        private String offerId;
        private List<Guest> guests;
    }

    @Data
    @AllArgsConstructor
    public static class Guest {
        private Name name;
        private Contact contact;
    }

    @Data
    @AllArgsConstructor
    public static class Name {
        private String firstName;
        private String lastName;
    }

    @Data
    @AllArgsConstructor
    public static class Contact {
        private String emailAddress;
    }
}