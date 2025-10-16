package ar.edu.utn.frc.backend.application.controller;

import ar.edu.utn.frc.backend.application.web.CreatePatRequest;
import ar.edu.utn.frc.backend.application.web.PersonalAccessTokenCreatedDto;
import ar.edu.utn.frc.backend.application.web.PersonalAccessTokenSummaryDto;
import ar.edu.utn.frc.backend.domain.service.PersonalAccessTokenService;
import ar.edu.utn.frc.backend.application.web.UserCreatedDto;
import ar.edu.utn.frc.backend.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final PersonalAccessTokenService patService;
    private final UserService userService;

    // POST /api/v1/users
    @PostMapping
    public ResponseEntity<UserCreatedDto> createUser() {
        var created = userService.create();
        var location = URI.create("/api/v1/users/%d".formatted(created.id()));
        return ResponseEntity.created(location).body(created);
    }

    // GET /api/v1/users/{userId}/personal_access_token
    @GetMapping("/{userId}/personal_access_token")
    public List<PersonalAccessTokenSummaryDto> listTokens(@PathVariable Long userId) {
        return patService.list(userId);
    }

    // DELETE /api/v1/users/{userId}/personal_access_token/{tokenId}
    @DeleteMapping("/{userId}/personal_access_token/{tokenId}")
    public ResponseEntity<Void> deleteToken(@PathVariable Long userId, @PathVariable Long tokenId) {
        patService.delete(userId, tokenId);
        return ResponseEntity.noContent().build();
    }

    // POST /api/v1/users/{userId}/personal_access_token
    @PostMapping("/{userId}/personal_access_token")
    public ResponseEntity<PersonalAccessTokenCreatedDto> createToken(
            @PathVariable Long userId,
            @RequestBody CreatePatRequest request
    ) {
        var created = patService.create(userId, request);
        var location = URI.create("/api/v1/users/%d/personal_access_token/%d".formatted(userId, created.id()));
        return ResponseEntity.created(location).body(created);
    }

    @ExceptionHandler(PersonalAccessTokenService.NotFoundException.class)
    public ResponseEntity<String> handle404(RuntimeException ex) {
        return ResponseEntity.status(404).body(ex.getMessage());
    }
}