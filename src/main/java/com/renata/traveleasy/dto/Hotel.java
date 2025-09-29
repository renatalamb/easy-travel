package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Hotel {
    private String type;
    private String hotelId;
    private String name;
}