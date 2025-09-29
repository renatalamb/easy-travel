package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
public class FlightOrderRequestDto {
    private DataBlock data;

    @Data
    @AllArgsConstructor
    public static class DataBlock {
        private String type;
        private List<AmadeusFlightOffer> flightOffers;
        private List<Traveler> travelers;
        private Remarks remarks;
        private TicketingAgreement ticketingAgreement;
        private List<ContactInfo> contacts;
    }

    // Traveler and its inner classes
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Traveler {
        private String id;
        private String dateOfBirth;
        private String gender;
        private Name name;
        private Contact contact;
        private List<Document> documents;
    }

    @Data
    @AllArgsConstructor
    public static class Name {
        private String firstName;
        private String lastName;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Contact {
        private String emailAddress;
        private List<Phone> phones;
    }

    @Data
    @AllArgsConstructor
    public static class Phone {
        private String deviceType;
        private String countryCallingCode;
        private String number;
    }

    @Data
    @AllArgsConstructor
    public static class Document {
        private String documentType;
        private String number;
        private String expiryDate;
        private String issuanceCountry;
        private String nationality;
        private boolean holder;
    }

    @Data
    @AllArgsConstructor
    public static class Remarks {
        private List<GeneralRemark> general;
    }

    @Data
    @AllArgsConstructor
    public static class GeneralRemark {
        private String subType;
        private String text;
    }

    @Data
    @AllArgsConstructor
    public static class TicketingAgreement {
        private String option;
        private String delay;
    }

    @Data
    @AllArgsConstructor
    public static class ContactInfo {
        private Name addresseeName;
        private Address address;
        private String purpose;
        private List<Phone> phones;
        private String companyName;
        private String emailAddress;
    }

    @Data
    @AllArgsConstructor
    public static class Address {
        private List<String> lines;
        private String postalCode;
        private String cityName;
        private String countryCode;
    }
}