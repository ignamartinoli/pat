package ar.edu.utn.frc.backend.application.web;

import java.time.OffsetDateTime;

public record PersonalAccessTokenCreatedDto(
        Long id,
        String name,
        String token, // <-- clear text secret (only here!)
        String tokenPrefix,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {}