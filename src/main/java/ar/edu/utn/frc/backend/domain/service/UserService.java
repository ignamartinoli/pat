package ar.edu.utn.frc.backend.domain.service;

import ar.edu.utn.frc.backend.application.web.UserCreatedDto;
import ar.edu.utn.frc.backend.domain.model.UserEntity;
import ar.edu.utn.frc.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserCreatedDto create() {
        var user = userRepository.save(UserEntity.builder().build());
        return new UserCreatedDto(user.getId());
    }
}