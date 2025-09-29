package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.HotelOffer;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class HotelOfferCache {

    private final Map<String, HotelOffer> offerCache = new ConcurrentHashMap<>();

    public void cacheOffer(String offerId, HotelOffer offer) {
        if (offer != null && offerId != null) {
            offerCache.put(offerId, offer);
        }
    }

    public Optional<HotelOffer> getOffer(String offerId) {
        return Optional.ofNullable(offerCache.get(offerId));
    }

    public void clearCache() {
        offerCache.clear();
    }
}