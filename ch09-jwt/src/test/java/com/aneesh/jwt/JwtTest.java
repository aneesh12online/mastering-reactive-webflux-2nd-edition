package com.aneesh.jwt;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
class JwtTest {

    @Autowired
    WebTestClient client;

    private String tokenFor(String user, String password) {
        return client.post().uri("/auth/token")
                .bodyValue(new TokenController.Login(user, password))
                .exchange()
                .expectStatus().isOk()
                .returnResult(TokenController.Token.class)
                .getResponseBody()
                .blockFirst()
                .accessToken();
    }

    private WebTestClient.ResponseSpec get(String uri, String token) {
        return client.get().uri(uri)
                .headers(h -> h.setBearerAuth(token))
                .exchange();
    }

    @Test
    void aWrongPasswordIsRejected() {
        client.post().uri("/auth/token")
                .bodyValue(new TokenController.Login("asha", "nope"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void ownersSeeOnlyTheirOwnBooking() {
        String token = tokenFor("asha", "asha-password");

        get("/api/bookings/1", token).expectStatus().isOk();
        get("/api/bookings/2", token).expectStatus().isForbidden();
        get("/api/bookings", token).expectStatus().isForbidden();
    }

    @Test
    void adminsSeeEverything() {
        String token = tokenFor("admin", "admin-password");

        get("/api/bookings", token)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2);
    }

    @Test
    void aTamperedTokenIsRejected() {
        String token = tokenFor("asha", "asha-password") + "x";

        get("/api/bookings/1", token)
                .expectStatus().isUnauthorized();
    }

    @Test
    void testsCanSkipTheTokenStep() {
        client.mutateWith(mockJwt().jwt(j -> j.subject("ravi")))
                .get().uri("/api/bookings/2")
                .exchange()
                .expectStatus().isOk();
    }
}
