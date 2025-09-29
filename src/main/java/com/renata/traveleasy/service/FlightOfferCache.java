package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.AmadeusFlightOffer;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FlightOfferCache {

    // A map to store flight offers, using the offer ID as the key.
    private final Map<String, AmadeusFlightOffer> offerCache = new ConcurrentHashMap<>();

    public void cacheOffer(AmadeusFlightOffer offer) {
        if (offer != null && offer.getId() != null) {
            offerCache.put(offer.getId(), offer);
        }
    }

    public Optional<AmadeusFlightOffer> getOffer(String offerId) {
        return Optional.ofNullable(offerCache.get(offerId));
    }

    // Optional: Method to clear cache periodically if needed.
    public void clearCache() {
        offerCache.clear();
    }
}