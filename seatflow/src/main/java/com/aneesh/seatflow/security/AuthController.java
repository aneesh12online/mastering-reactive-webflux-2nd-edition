package com.aneesh.seatflow.security;

import java.time.Duration;
import java.time.Instant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record Signup(
            @Pattern(regexp = "[a-z0-9]{3,30}") String username,
            @Size(min = 12, max = 72) String password) { }

    public record Login(String username, String password) { }

    public record Token(String accessToken, long expiresIn) { }

    private static final Duration LIFETIME = Duration.ofMinutes(15);

    private final AccountService accounts;
    private final ReactiveAuthenticationManager manager;
    private final JwtEncoder encoder;

    public AuthController(AccountService accounts,
            ReactiveAuthenticationManager manager,
            JwtEncoder encoder) {
        this.accounts = accounts;
        this.manager = manager;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Void> register(@Valid @RequestBody Signup signup) {
        return accounts
                .create(signup.username(), signup.password(), "USER")
                .then();
    }

    @PostMapping("/token")
    public Mono<Token> token(@RequestBody Login login) {
        var credentials = UsernamePasswordAuthenticationToken
                .unauthenticated(
                        login.username(), login.password());
        return manager.authenticate(credentials).map(this::issue);
    }

    private Token issue(Authentication user) {
        Instant now = Instant.now();
        var roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .toList();
        var claims = JwtClaimsSet.builder()
                .issuer("seatflow")
                .subject(user.getName())
                .claim("roles", roles)
                .issuedAt(now)
                .expiresAt(now.plus(LIFETIME))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = encoder
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();
        return new Token(value, LIFETIME.toSeconds());
    }
}
