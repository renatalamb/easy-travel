package com.renata.traveleasy.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarOfferDto {
    private String offerId;
    private String carType;
    private String carCategory;
    private BigDecimal totalCost;
    private String currency;
}
