package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Segment {
    private String id;
    private Departure departure;
    private Arrival arrival;
    private String carrierCode;
    private String number;
    private Aircraft aircraft;
    private Operating operating;
    private String duration;
    private int numberOfStops;
}

// Necessary inner classes
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class Aircraft {
    private String code;
}

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class Operating {
    private String carrierCode;
}