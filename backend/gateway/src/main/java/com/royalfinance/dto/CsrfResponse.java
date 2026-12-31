package com.royalfinance.dto;

/** The CSRF token, and the name of the header to send it in. */
public record CsrfResponse(String headerName, String token) {
}
