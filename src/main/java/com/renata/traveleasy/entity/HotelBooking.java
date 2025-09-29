package com.renata.traveleasy.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("HOTEL")
public class HotelBooking extends Booking {

    private String hotelId;
    private String offerId;
    private String cityCode;
    private String hotelName;
    private String checkInDate;
    private String checkOutDate;
}