package com.aneesh.security;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockUser;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
class SecurityTest {

    @Autowired
    WebTestClient client;

    @Test
    void eventsArePublic() {
        client.get().uri("/api/events")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void anonymousCallersAreRejected() {
        client.get().uri("/api/me")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void aNewAccountCanSignIn() {
        client.post().uri("/api/accounts")
                .bodyValue(new ApiController.Signup(
                        "asha", "correct-horse-battery"))
                .exchange()
                .expectStatus().isCreated();

        client.get().uri("/api/me")
                .headers(h -> h.setBasicAuth(
                        "asha", "correct-horse-battery"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("asha");
    }

    @Test
    void usersCannotReachAdminPaths() {
        client.mutateWith(mockUser().roles("USER"))
                .get().uri("/api/admin/accounts")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void adminsCan() {
        client.mutateWith(mockUser().roles("ADMIN"))
                .get().uri("/api/admin/accounts")
                .exchange()
                .expectStatus().isOk();
    }
}
