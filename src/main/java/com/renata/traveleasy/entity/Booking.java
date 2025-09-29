package com.renata.traveleasy.entity;

import com.renata.traveleasy.model.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "booking")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "booking_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Booking {

    public enum BookingStatus {
        CONFIRMED,
        CANCELED
    }

    public enum BookingType {
        FLIGHT, HOTEL, CAR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_type", insertable = false, updatable = false)
    private BookingType type;

    @Column(name = "booking_reference_api")
    private String bookingReferenceApi; // The reference returned by the external API

    private BigDecimal totalPrice;
    private String currency;
    private LocalDateTime bookingDate;
}