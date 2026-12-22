package pl.agh.to.cinema.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.model.Roles;

import java.util.List;

public class CustomUserDetails
        extends org.springframework.security.core.userdetails.User {

    private final Long userId;
    private final Roles role;
    private final String securityStamp;

    public CustomUserDetails(User user) {
        super(
                user.getLogin(),
                user.getPasswordHash(),
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                ))
        );

        this.userId = user.getId();
        this.role = user.getRole();
        this.securityStamp = user.getSecurityStamp();
    }

    public Long getUserId() {
        return userId;
    }

    public Roles getRole() {
        return role;
    }

    public String getSecurityStamp() {
        return securityStamp;
    }
}