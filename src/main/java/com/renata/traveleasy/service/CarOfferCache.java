package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.CarOfferDto;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CarOfferCache {

    private final Map<String, CarOfferDto> offerCache = new ConcurrentHashMap<>();

    public void cacheOffer(CarOfferDto offer) {
        if (offer != null && offer.getOfferId() != null) {
            offerCache.put(offer.getOfferId(), offer);
        }
    }

    public Optional<CarOfferDto> getOffer(String offerId) {
        return Optional.ofNullable(offerCache.get(offerId));
    }

    public void clearCache() {
        offerCache.clear();
    }
}