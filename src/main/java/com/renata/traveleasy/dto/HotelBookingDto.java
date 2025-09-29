package com.renata.traveleasy.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelBookingDto {
    private String hotelId;
    private String offerId;
    private int numberOfGuests;

    @NotBlank(message = "A data de check-in é obrigatória.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use o formato AAAA-MM-DD.")
    private String checkInDate;

    @NotBlank(message = "A data de check-out é obrigatória.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use o formato AAAA-MM-DD.")
    private String checkOutDate;

    @NotBlank(message = "O nome do hóspede não pode estar em branco.")
    private String guestFirstName;

    @NotBlank(message = "O apelido do hóspede não pode estar em branco.")
    private String guestLastName;

    @NotBlank(message = "O email do hóspede não pode estar em branco.")
    @Email(message = "Por favor, insira um email válido.")
    private String guestEmail;

    private String cityCode;
    private BigDecimal totalPrice;
    private String currency;
    private String hotelName;
}