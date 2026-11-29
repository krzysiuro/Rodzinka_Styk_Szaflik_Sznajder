package pl.agh.to.cinema.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import pl.agh.to.cinema.repository.UserRepository;

@Component
public class JwtUserValidator implements OAuth2TokenValidator<Jwt> {

    private final UserRepository userRepository;

    public JwtUserValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        Object userIdClaim = jwt.getClaims().get("userId");
        String securityStamp = jwt.getClaimAsString("securityStamp");
        String role = jwt.getClaimAsString("role");

        if (!(userIdClaim instanceof Number userId)
                || securityStamp == null
                || role == null) {
            return invalidToken();
        }

        return userRepository.findById(userId.longValue())
                .filter(user -> user.getSecurityStamp().equals(securityStamp))
                .filter(user -> user.getLogin().equals(jwt.getSubject()))
                .filter(user -> role.equals("ROLE_" + user.getRole().name()))
                .map(user -> OAuth2TokenValidatorResult.success())
                .orElseGet(this::invalidToken);
    }

    private OAuth2TokenValidatorResult invalidToken() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                        "invalid_token",
                        "Token is no longer valid",
                        null
                )
        );
    }
}