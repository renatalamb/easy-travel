package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.AccessTokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;

@Service
public class AmadeusAuthService {

    @Value("${amadeus.api.client-id}")
    private String clientId;

    @Value("${amadeus.api.client-secret}")
    private String clientSecret;

    @Value("${amadeus.api.base-url}")
    private String amadeusApiBaseUrl;

    private final RestTemplate restTemplate;
    private AccessTokenResponse accessToken;
    private Instant tokenFetchTime;

    public AmadeusAuthService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getAccessToken() {
        if (accessToken != null && !isTokenExpired()) {
            return accessToken.getAccessToken();
        }
        authenticate();
        return accessToken != null ? accessToken.getAccessToken() : null;
    }

    private void authenticate() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<AccessTokenResponse> response = restTemplate.postForEntity(
                    amadeusApiBaseUrl + "/v1/security/oauth2/token",
                    request,
                    AccessTokenResponse.class);

            if (response.getBody() != null) {
                this.accessToken = response.getBody();
                this.tokenFetchTime = Instant.now(); // Save the current time
            }

        } catch (Exception e) {
            System.err.println("Erro ao autenticar com a API da Amadeus: " + e.getMessage());
        }
    }

    private boolean isTokenExpired() {
        if (accessToken == null || tokenFetchTime == null) {
            return true;
        }
        long expiresInSeconds = accessToken.getExpiresIn();
        return Instant.now().isAfter(tokenFetchTime.plusSeconds(expiresInSeconds - 30)); // -30 for a safety margin
    }
}