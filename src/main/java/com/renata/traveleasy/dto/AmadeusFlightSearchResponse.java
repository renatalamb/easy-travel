package com.renata.traveleasy.dto;

import lombok.Data;
import java.util.List;

@Data
public class AmadeusFlightSearchResponse {
    private List<AmadeusFlightOffer> data;
}