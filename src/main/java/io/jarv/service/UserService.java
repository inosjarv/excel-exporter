package io.jarv.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.jarv.model.User;
import io.jarv.model.header.Header;
import io.jarv.model.renderer.StyleType;

public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public List<User> getUsers() {
        log.info("Fetching users...");
        return IntStream.rangeClosed(1, 1000)
                .mapToObj(i -> new User(
                        "User " + i,
                        "user.%s@gmail.com".formatted(String.valueOf(i).repeat(4)),
                        20 + (i % 50),
                        "https://example.com/avatar-%d.jpg".formatted(i),
                        i % 2 == 0,
                        "2022-01-01",
                        Instant.now().toString()))
                .toList();
    }

    public List<Header<User>> getUserHeaders() {
        return List.of(
            Header.url("Name", User::name, User::avatarUrl),
            Header.of("Email", User::email),
            Header.of("Age", u -> Optional.ofNullable(u.age()).map(String::valueOf).orElse(""), StyleType.NUMBER),
            Header.of("Active", u -> Optional.ofNullable(u.isActive()).map(String::valueOf).orElse(""), StyleType.BOOLEAN),
            Header.of("Added At", User::addedAt, StyleType.DATE),
            Header.of("Updated At", User::updatedAt, StyleType.DATETIME)
        );
    }
}
