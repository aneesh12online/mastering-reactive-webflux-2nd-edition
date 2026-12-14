package com.aneesh.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
public class ApiController {

    public record Signup(
            @NotBlank String username,
            @Size(min = 12, max = 72) String password) { }

    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    public ApiController(AccountRepository accounts,
            PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @PostMapping("/api/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<String> signUp(@Valid @RequestBody Signup signup) {
        // BCrypt is slow on purpose: keep it off the event loop
        return Mono.fromCallable(
                        () -> encoder.encode(signup.password()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(hash -> accounts.save(new Account(
                        null, signup.username(), hash, "USER")))
                .map(Account::username)
                .onErrorMap(DataIntegrityViolationException.class,
                        e -> new ResponseStatusException(
                                HttpStatus.CONFLICT, "Name taken"));
    }

    @GetMapping("/api/events")
    public Flux<String> events() {
        return Flux.just("Reactive Summit");
    }

    @GetMapping("/api/me")
    public Mono<String> me(
            @AuthenticationPrincipal Mono<UserDetails> user) {
        return user.map(UserDetails::getUsername);
    }

    @GetMapping("/api/admin/accounts")
    public Flux<String> allAccounts() {
        return accounts.findAll().map(Account::username);
    }
}
