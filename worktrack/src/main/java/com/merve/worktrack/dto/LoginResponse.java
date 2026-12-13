
package com.merve.worktrack.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn
) {
}
