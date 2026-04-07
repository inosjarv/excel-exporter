package io.jarv.model;

public record User(String name, 
    String email, 
    Integer age, 
    String avatarUrl, 
    Boolean isActive,
    String addedAt, 
    String updatedAt) {}
