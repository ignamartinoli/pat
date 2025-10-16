package ar.edu.utn.frc.backend.application.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(of={"token"})
@EqualsAndHashCode(of={"token"})
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class PersonalAccessTokenCreatedResponse {
    String token;
}
