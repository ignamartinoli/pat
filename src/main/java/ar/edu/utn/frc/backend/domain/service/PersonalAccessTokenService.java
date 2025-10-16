package ar.edu.utn.frc.backend.domain.service;

import ar.edu.utn.frc.backend.application.web.CreatePatRequest;
import ar.edu.utn.frc.backend.application.web.PersonalAccessTokenCreatedDto;
import ar.edu.utn.frc.backend.application.web.PersonalAccessTokenSummaryDto;
import ar.edu.utn.frc.backend.domain.model.PersonalAccessTokenEntity;
import ar.edu.utn.frc.backend.domain.model.UserEntity;
import ar.edu.utn.frc.backend.domain.repository.PersonalAccessTokenRepository;
import ar.edu.utn.frc.backend.domain.repository.UserRepository;
import com.google.common.hash.Hashing;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalAccessTokenService {

    private final UserRepository userRepository;
    private final PersonalAccessTokenRepository tokenRepository;

    // You can externalize these via @Value if you want them configurable
    private static final int TOKEN_LENGTH = 64;
    private static final int PREFIX_LENGTH = 10;

    /* =========================
       Read
       ========================= */
    @Transactional(readOnly = true)
    public List<PersonalAccessTokenSummaryDto> list(Long userId) {
        ensureUserExists(userId);
        return tokenRepository.findAllByUserId(userId)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    /* =========================
       Delete
       ========================= */
    @Transactional
    public void delete(Long userId, Long tokenId) {
        long deleted = tokenRepository.deleteByIdAndUserId(tokenId, userId);
        if (deleted == 0) throw new NotFoundException("Token not found for user");
    }

    /* =========================
       Create
       ========================= */
    @Transactional
    public PersonalAccessTokenCreatedDto create(Long userId, CreatePatRequest req) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // 1) Generate a random alphanumeric token
        String clear = RandomStringUtils.randomAlphanumeric(TOKEN_LENGTH);

        // 2) Hash it with SHA-256 (store only the hash)
        String tokenHash = Hashing.sha256()
                .hashString(clear, StandardCharsets.UTF_8)
                .toString();

        // 3) Keep a short non-secret prefix to help users identify tokens
        String prefix = clear.substring(0, PREFIX_LENGTH);

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime expiresAt = (req.expiresInDays() == null) ? null : now.plusDays(req.expiresInDays());

        var entity = PersonalAccessTokenEntity.builder()
                .user(user)
                .name(req.name())
                .tokenHash(tokenHash)
                .tokenPrefix(prefix)
                .createdAt(now)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();

        var saved = tokenRepository.save(entity);

        // Return the clear token ONCE
        return new PersonalAccessTokenCreatedDto(
                saved.getId(),
                saved.getName(),
                clear,
                saved.getTokenPrefix(),
                saved.getCreatedAt(),
                saved.getExpiresAt()
        );
    }

    /* =========================
       Helpers
       ========================= */
    private void ensureUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found");
        }
    }

    private PersonalAccessTokenSummaryDto toSummary(PersonalAccessTokenEntity e) {
        return new PersonalAccessTokenSummaryDto(
                e.getId(),
                e.getName(),
                e.getTokenPrefix(),
                e.getCreatedAt(),
                e.getLastUsedAt(),
                e.getExpiresAt()
        );
    }

    // Minimal 404 exception (you can move to @ControllerAdvice)
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String msg) { super(msg); }
    }
}