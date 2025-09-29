package com.renata.traveleasy.dto;

import lombok.AllArgsConstructor;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarSearchResponseDto {
    private List<CarOfferDto> offers;
}
