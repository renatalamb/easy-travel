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
@DiscriminatorValue("CAR")
public class CarBooking extends Booking {

    private String carOfferId;
    private String pickUpLocation;
    private String dropOffLocation;
    private String carType;
    private String pickUpDate;
    private String dropOffDate;
}