package ar.edu.utn.frc.backend.application.web;

import java.time.OffsetDateTime;

public record PersonalAccessTokenSummaryDto(
        Long id,
        String name,
        String tokenPrefix,
        OffsetDateTime createdAt,
        OffsetDateTime lastUsedAt,
        OffsetDateTime expiresAt
) {}