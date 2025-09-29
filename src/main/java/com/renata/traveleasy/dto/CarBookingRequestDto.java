package com.renata.traveleasy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class CarBookingRequestDto {
    private String offerId;
    private String carType;

    @NotBlank(message = "O local de recolha é obrigatório.")
    private String pickUpLocation;

    private BigDecimal totalPrice;
    private String currency;

    @NotBlank(message = "O local de devolução é obrigatório.")
    private String dropOffLocation;

    @NotBlank(message = "A data de recolha é obrigatória.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use o formato AAAA-MM-DD.")
    private String pickUpDate;

    @NotBlank(message = "A data de devolução é obrigatória.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use o formato AAAA-MM-DD.")
    private String dropOffDate;
}