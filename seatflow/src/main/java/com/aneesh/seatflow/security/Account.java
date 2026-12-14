package com.aneesh.seatflow.security;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("accounts")
public record Account(
        @Id Long id,
        String username,
        String password,
        String role) { }
