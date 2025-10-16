package ar.edu.utn.frc.backend.application.web;

public record CreatePatRequest(
        String name,
        Integer expiresInDays // nullable for non-expiring
) {}