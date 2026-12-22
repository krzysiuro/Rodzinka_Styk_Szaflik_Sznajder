package pl.agh.to.cinema.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.repository.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.AccessDeniedException;

@Service
public class UserAuthorizationService {

    private final UserRepository userRepository;

    public UserAuthorizationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private boolean hasRole(Authentication authentication, Roles role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority()
                        .equals("ROLE_" + role.name()));
    }

    private boolean isOwner(Authentication authentication, User user) {
        if (!(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        Object userIdClaim = jwt.getClaims().get("userId");

        return userIdClaim instanceof Number userId
                && user.getId().equals(userId.longValue());
    }

    public boolean canRead(Authentication authentication, Long userId) {
        if (hasRole(authentication, Roles.ADMIN)) {
            return true;
        }
        return userRepository.findById(userId)
                .map(user -> canReadUser(authentication, user))
                .orElse(false);
    }

    public boolean canReadByLogin(Authentication authentication, String login) {
        if (hasRole(authentication, Roles.ADMIN)) {
            return true;
        }
        return userRepository.findByLogin(login)
                .map(user -> canReadUser(authentication, user))
                .orElse(false);
    }

    private boolean canReadUser(Authentication authentication, User user) {

        if (hasRole(authentication, Roles.ADMIN)
                || isOwner(authentication, user)) {
            return true;
        }

        return hasRole(authentication, Roles.MANAGER)
                && (user.getRole() == Roles.WORKER
                || user.getRole() == Roles.CLIENT);
    }

    public boolean canUpdate(Authentication authentication, Long userId) {

        return userRepository.findById(userId)
                .map(user ->
                        hasRole(authentication, Roles.ADMIN)
                                || isOwner(authentication, user)
                                || (hasRole(authentication, Roles.MANAGER)
                                && user.getRole() == Roles.WORKER))
                .orElse(false);
    }

    public boolean canDelete(Authentication authentication, Long userId) {

        return userRepository.findById(userId)
                .map(user ->
                        hasRole(authentication, Roles.ADMIN)
                                || (hasRole(authentication, Roles.CLIENT)
                                && isOwner(authentication, user))
                                || (hasRole(authentication, Roles.MANAGER)
                                && user.getRole() == Roles.WORKER))
                .orElse(false);
    }

    public boolean canCreate(Authentication authentication, Roles role) {

        if (role == null) {
            return false;
        }

        if (hasRole(authentication, Roles.ADMIN)) {
            return true;
        }

        return hasRole(authentication, Roles.MANAGER)
                && role == Roles.WORKER;
    }

    public User requireCurrentUser(Authentication authentication) {

        if (!(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new AccessDeniedException("Invalid authentication");
        }

        Object userIdClaim = jwt.getClaims().get("userId");

        if (!(userIdClaim instanceof Number userId)) {
            throw new AccessDeniedException("Invalid user ID");
        }

        User user = userRepository.findByIdForUpdate(userId.longValue())
                .orElseThrow(() ->
                        new AccessDeniedException("User no longer exists"));

        if (!user.getSecurityStamp().equals(
                jwt.getClaimAsString("securityStamp"))
                || !user.getLogin().equals(jwt.getSubject())
                || !("ROLE_" + user.getRole().name())
                .equals(jwt.getClaimAsString("role"))) {

            throw new AccessDeniedException("User permissions have changed");
        }

        return user;
    }
}