package com.royalfinance.dto;

/** What the outside may see about a user. The password hash is not here. */
public record UserResponse(Long id, String email) {
}
