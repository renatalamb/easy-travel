package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Price {
    private String currency;
    private String total;
    private String base;
    private String grandTotal;
    private List<Fee> fees;
    private List<Tax> taxes;
}

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class Fee {
    private String amount;
    private String type;
}

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class Tax {
    private String amount;
    private String code;
}