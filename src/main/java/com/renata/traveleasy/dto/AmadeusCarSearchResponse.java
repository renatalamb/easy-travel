package com.renata.traveleasy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AmadeusCarSearchResponse {
    private DataBlock data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DataBlock {
        @JsonProperty("search_results")
        private List<SearchResult> searchResults;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SearchResult {
        @JsonProperty("car_model")
        private String carModel;
        @JsonProperty("car_type")
        private String carCategory;
        @JsonProperty("price_for_display")
        private String priceForDisplay;
        @JsonProperty("currency")
        private String currency;
    }
}