package pl.agh.to.cinema.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.CreateUserRequest;
import pl.agh.to.cinema.dto.UpdateUserRequest;
import java.nio.charset.StandardCharsets;
import pl.agh.to.cinema.security.UserAuthorizationService;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserAuthorizationService userAuthorizationService;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserAuthorizationService userAuthorizationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userAuthorizationService = userAuthorizationService;
    }

    @Transactional
    public User registerUser(CreateUserRequest request) {
        User user = mapToUser(request);
        user.setRole(Roles.CLIENT);

        return saveNewUser(user);
    }

    @Transactional
    public User createUser(CreateUserRequest request, Authentication authentication) {
        lockAdministrators();
        userAuthorizationService.requireCurrentUser(authentication);

        if (request.role() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User role is required"
            );
        }

        if (!userAuthorizationService.canCreate(authentication, request.role())) {
            throw new AccessDeniedException("Access denied");
        }

        User user = mapToUser(request);
        user.setRole(request.role());

        return saveNewUser(user);
    }

    @Transactional
    public User createUser(User user) {
        if (user.getRole() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User role is required"
            );
        }

        return saveNewUser(user);
    }

    private User mapToUser(CreateUserRequest request) {
        User user = new User();

        user.setName(request.name());
        user.setSurname(request.surname());
        user.setLogin(request.login());
        user.setEmail(request.email());
        user.setPasswordHash(request.password());
        user.setDateOfBirth(request.dateOfBirth());

        return user;
    }

    private User saveNewUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with email already exists"
            );
        }
        if (userRepository.existsByLogin(user.getLogin())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with login already exists"
            );
        }

        user.setId(null);
        user.setPasswordHash(encodePassword(user.getPasswordHash()));
        user.regenerateSecurityStamp();

        return userRepository.save(user);
    }


    @Transactional
    public User updateUser(long id, UpdateUserRequest request, Authentication authentication){
        lockAdministrators();
        userAuthorizationService.requireCurrentUser(authentication);

        User existingUser = userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User with id: " + id + " not found"
                ));

        if (!userAuthorizationService.canUpdate(authentication, id)){
            throw new AccessDeniedException("Access denied");
        }

        if (!existingUser.getLogin().equals(request.login()) && userRepository.existsByLogin(request.login())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with login already exists"
            );
        }

        existingUser.setLogin(request.login());
        existingUser.setPasswordHash(
                encodePassword(request.password())
        );

        existingUser.regenerateSecurityStamp();

        return userRepository.save(existingUser);
    }

    @Transactional
    public void deleteUser(long id, Authentication authentication){
        lockAdministrators();
        userAuthorizationService.requireCurrentUser(authentication);

        User user = userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User with id: " + id + " not found"
                ));

        if (!userAuthorizationService.canDelete(authentication, id)) {
            throw new AccessDeniedException("Access denied");
        }

        if (user.getRole() == Roles.ADMIN && userRepository.countByRoles(Roles.ADMIN) <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete last admin"
            );
        }
        userRepository.delete(user);
    }

    @Transactional
    public User changeRole(long id, Roles newRole, Authentication authentication) {
        lockAdministrators();

        User currentUser = userAuthorizationService.requireCurrentUser(authentication);

        if (currentUser.getRole() != Roles.ADMIN) {
            throw new AccessDeniedException("Access denied");
        }

        User user = userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User with id: " + id + " not found"
                ));

        if (user.getRole() == Roles.ADMIN
                && newRole != Roles.ADMIN
                && userRepository.countByRoles(Roles.ADMIN) <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot change the role of the last administrator"
            );
        }

        user.setRole(newRole);
        user.regenerateSecurityStamp();

        return userRepository.save(user);
    }

    public List<User> getAllUsers(Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return userRepository.findAll();
        }

        return userRepository.findByRolesIn(
                List.of(Roles.CLIENT, Roles.WORKER)
        );
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User with id: " + id + " not found"
                ));
    }

    public User getUserByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User with login: " + login + " not found"
                ));
    }

    private void lockAdministrators() {
        userRepository.findByRolesForUpdate(Roles.ADMIN);
    }

    private String encodePassword(String password) {
        if (password == null
                || password.isBlank()
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid password length"
            );
        }

        return passwordEncoder.encode(password);
    }

}
