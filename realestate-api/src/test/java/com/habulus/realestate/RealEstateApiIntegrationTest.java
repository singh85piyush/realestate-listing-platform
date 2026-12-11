package com.habulus.realestate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:mysql://localhost:3306/realestate_test_db"
        }
)
@ActiveProfiles("demo")
class RealEstateApiIntegrationTest {

    @LocalServerPort
    private int port;

    private RestClient client() {
        return RestClient.create(
                "http://localhost:" + port
        );
    }

    private String login(String email, String password) {

        assertNotNull(password, "Demo password is not configured");

        Map response = client()
                .post()
                .uri("/api/auth/login")
                .body(Map.of(
                        "email", email,
                        "password", password
                ))
                .retrieve()
                .body(Map.class);

        assertNotNull(response);

        String token = (String) response.get("token");

        assertNotNull(token);

        return token;
    }

    private Map<String, Object> listingRequest() {

        return Map.of(
                "title", "Test Apartment " + UUID.randomUUID(),
                "description", "Integration test property",
                "cityId", 5,
                "askingPrice", 9000000,
                "amenityIds", List.of(1, 2)
        );
    }

    private Map createListing(String token) {

        Map response = client()
                .post()
                .uri("/api/listings")
                .headers(h -> h.setBearerAuth(token))
                .body(listingRequest())
                .retrieve()
                .body(Map.class);

        assertNotNull(response);

        return response;
    }

    private long createOffer(
            String token,
            long listingId,
            long amount
    ) {

        Map response = client()
                .post()
                .uri("/api/offers")
                .headers(h -> h.setBearerAuth(token))
                .body(Map.of(
                        "listingId", listingId,
                        "offerAmount", amount
                ))
                .retrieve()
                .body(Map.class);

        assertNotNull(response);

        return ((Number) response.get("id")).longValue();
    }

    private int acceptOffer(
            String token,
            long listingId,
            long offerId
    ) {

        try {

            return client()
                    .patch()
                    .uri(
                            "/api/offers/{listingId}/{offerId}/accept",
                            listingId,
                            offerId
                    )
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode()
                    .value();

        } catch (HttpClientErrorException ex) {

            return ex.getStatusCode().value();
        }
    }

    @Test
    void shouldFilterListingsByCityAndPrice() {

        Map response = client()
                .get()
                .uri(
                        "/api/listings?city=Pune&maxPrice=10000000&page=0&size=10"
                )
                .retrieve()
                .body(Map.class);

        assertNotNull(response);

        List<?> listings = (List<?>) response.get("content");

        assertNotNull(listings);
        assertFalse(listings.isEmpty());

        for (Object item : listings) {

            Map<?, ?> listing = (Map<?, ?>) item;

            assertEquals("Pune", listing.get("city"));

            double price =
                    ((Number) listing.get("askingPrice"))
                            .doubleValue();

            assertTrue(price <= 10000000);
        }
    }

    @Test
    void shouldRejectStaleUpdatesAndBuyerListingCreation() {

        String agentToken = login(
                "rahul@example.com",
                System.getenv("DEMO_AGENT_PASSWORD")
        );

        String buyerToken = login(
                "vikram@example.com",
                System.getenv("DEMO_BUYER_PASSWORD")
        );

        Map listing = createListing(agentToken);

        long id =
                ((Number) listing.get("id")).longValue();

        long version =
                ((Number) listing.get("version")).longValue();

        Map<String, Object> update = Map.of(
                "version", version,
                "listing", listingRequest()
        );

        client()
                .put()
                .uri("/api/listings/{id}", id)
                .headers(h -> h.setBearerAuth(agentToken))
                .body(update)
                .retrieve()
                .toBodilessEntity();

        HttpClientErrorException conflict = assertThrows(
                HttpClientErrorException.class,
                () -> client()
                        .put()
                        .uri("/api/listings/{id}", id)
                        .headers(h -> h.setBearerAuth(agentToken))
                        .body(update)
                        .retrieve()
                        .toBodilessEntity()
        );

        assertEquals(
                409,
                conflict.getStatusCode().value()
        );

        HttpClientErrorException forbidden = assertThrows(
                HttpClientErrorException.class,
                () -> client()
                        .post()
                        .uri("/api/listings")
                        .headers(h -> h.setBearerAuth(buyerToken))
                        .body(listingRequest())
                        .retrieve()
                        .toBodilessEntity()
        );

        assertEquals(
                403,
                forbidden.getStatusCode().value()
        );
    }

    @Test
    void shouldAllowOnlyOneConcurrentOfferAcceptance() {

        String agentToken = login(
                "rahul@example.com",
                System.getenv("DEMO_AGENT_PASSWORD")
        );

        String buyerOneToken = login(
                "vikram@example.com",
                System.getenv("DEMO_BUYER_PASSWORD")
        );

        String buyerTwoToken = login(
                "amit@example.com",
                System.getenv("DEMO_BUYER_PASSWORD")
        );

        Map listing = createListing(agentToken);

        long listingId =
                ((Number) listing.get("id")).longValue();

        long offerOne = createOffer(
                buyerOneToken,
                listingId,
                8800000
        );

        long offerTwo = createOffer(
                buyerTwoToken,
                listingId,
                8900000
        );

        CompletableFuture<Integer> first =
                CompletableFuture.supplyAsync(
                        () -> acceptOffer(
                                agentToken,
                                listingId,
                                offerOne
                        )
                );

        CompletableFuture<Integer> second =
                CompletableFuture.supplyAsync(
                        () -> acceptOffer(
                                agentToken,
                                listingId,
                                offerTwo
                        )
                );

        List<Integer> results = List.of(
                first.join(),
                second.join()
        );

        long successful = results.stream()
                .filter(code -> code >= 200 && code < 300)
                .count();

        assertEquals(1L, successful);

        assertEquals(
                1L,
                results.stream()
                        .filter(code -> code >= 400 && code < 500)
                        .count()
        );

        Map updatedListing = client()
                .get()
                .uri("/api/listings/{id}", listingId)
                .retrieve()
                .body(Map.class);

        assertNotNull(updatedListing);

        assertEquals(
                "SOLD",
                updatedListing.get("status")
        );

        List<?> offers = client()
                .get()
                .uri("/api/offers/mine")
                .headers(h -> h.setBearerAuth(agentToken))
                .retrieve()
                .body(List.class);

        assertNotNull(offers);

        long accepted = offers.stream()
                .map(item -> (Map<?, ?>) item)
                .filter(item ->
                        ((Number) item.get("listingId"))
                                .longValue() == listingId
                )
                .filter(item ->
                        "ACCEPTED".equals(item.get("status"))
                )
                .count();

        long rejected = offers.stream()
                .map(item -> (Map<?, ?>) item)
                .filter(item ->
                        ((Number) item.get("listingId"))
                                .longValue() == listingId
                )
                .filter(item ->
                        "REJECTED".equals(item.get("status"))
                )
                .count();

        assertEquals(1L, accepted);
        assertEquals(1L, rejected);
    }
}