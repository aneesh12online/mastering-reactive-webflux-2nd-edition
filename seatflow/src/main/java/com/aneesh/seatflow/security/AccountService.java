package com.aneesh.seatflow.security;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class AccountService implements ReactiveUserDetailsService {

    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    public AccountService(AccountRepository accounts,
            PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return accounts.findByUsername(username)
                .map(a -> User.withUsername(a.username())
                        .password(a.password())
                        .roles(a.role())
                        .build());
    }

    public Mono<Account> create(String username, String password,
            String role) {
        return Mono.fromCallable(() -> encoder.encode(password))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(hash -> accounts.save(new Account(
                        null, username, hash, role)))
                .onErrorMap(DataIntegrityViolationException.class,
                        e -> new ResponseStatusException(
                                HttpStatus.CONFLICT, "Name taken"));
    }
}
