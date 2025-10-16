package ar.edu.utn.frc.backend.domain.repository;

import ar.edu.utn.frc.backend.domain.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {}