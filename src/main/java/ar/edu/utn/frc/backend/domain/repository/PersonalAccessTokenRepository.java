package ar.edu.utn.frc.backend.domain.repository;

import ar.edu.utn.frc.backend.domain.model.PersonalAccessTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonalAccessTokenRepository extends JpaRepository<PersonalAccessTokenEntity, Long> {
    List<PersonalAccessTokenEntity> findAllByUserId(Long userId);
    Optional<PersonalAccessTokenEntity> findByIdAndUserId(Long id, Long userId);
    long deleteByIdAndUserId(Long id, Long userId);
}