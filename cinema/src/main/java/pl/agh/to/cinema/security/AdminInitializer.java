package pl.agh.to.cinema.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.repository.UserRepository;
import pl.agh.to.cinema.service.UserService;

@Component @Order(1)
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    @Value("${ADMIN_LOGIN:admin}")
    private String adminLogin;

    @Value("${ADMIN_EMAIL:admin@cinema.local}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    public AdminInitializer(UserRepository userRepository,
                            UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {

        if (userRepository.existsByRoles(Roles.ADMIN)) {
            return;
        }

        if (adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD must be configured"
            );
        }

        User admin = new User();

        admin.setName("System");
        admin.setSurname("Administrator");
        admin.setLogin(adminLogin);
        admin.setEmail(adminEmail);
        admin.setPasswordHash(adminPassword);
        admin.setRole(Roles.ADMIN);

        userService.createUser(admin);
    }
}