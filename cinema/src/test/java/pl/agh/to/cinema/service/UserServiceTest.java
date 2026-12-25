package pl.agh.to.cinema.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.CreateUserRequest;
import pl.agh.to.cinema.dto.UpdateUserRequest;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.repository.UserRepository;
import pl.agh.to.cinema.security.UserAuthorizationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserAuthorizationService userAuthorizationService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_shouldSaveClientWithEncodedPassword() {
        CreateUserRequest request = new CreateUserRequest(
                "Jan", "Kowalski", "jankow", "jan@example.com",
                "strongPass123", LocalDate.of(2000, 1, 1), null
        );

        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);
        when(userRepository.existsByLogin("jankow")).thenReturn(false);
        when(passwordEncoder.encode("strongPass123")).thenReturn("hashedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.registerUser(request);

        assertEquals(Roles.CLIENT, result.getRole());
        assertEquals("hashedPass", result.getPasswordHash());
        assertEquals("jankow", result.getLogin());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_shouldThrowConflictWhenEmailExists() {
        CreateUserRequest request = new CreateUserRequest(
                "Jan", "Kowalski", "jankow", "jan@example.com",
                "strongPass123", LocalDate.of(2000, 1, 1), null
        );

        when(userRepository.existsByEmail("jan@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_shouldThrowConflictWhenLoginExists() {
        CreateUserRequest request = new CreateUserRequest(
                "Jan", "Kowalski", "jankow", "jan@example.com",
                "strongPass123", LocalDate.of(2000, 1, 1), null
        );

        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);
        when(userRepository.existsByLogin("jankow")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_shouldThrowBadRequestWhenPasswordTooShort() {
        CreateUserRequest request = new CreateUserRequest(
                "Jan", "Kowalski", "jankow", "jan@example.com",
                "short", LocalDate.of(2000, 1, 1), null
        );

        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);
        when(userRepository.existsByLogin("jankow")).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_shouldThrowBadRequestWhenRoleIsNull() {
        Authentication auth = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");
        CreateUserRequest request = new CreateUserRequest(
                "Anna", "Nowak", "annanow", "anna@example.com",
                "strongPass123", LocalDate.of(1998, 5, 10), null
        );

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.createUser(request, auth)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void createUser_shouldThrowAccessDeniedWhenCannotCreateRole() {
        Authentication auth = new TestingAuthenticationToken("manager", null, "ROLE_MANAGER");
        CreateUserRequest request = new CreateUserRequest(
                "Anna", "Nowak", "annanow", "anna@example.com",
                "strongPass123", LocalDate.of(1998, 5, 10), Roles.ADMIN
        );

        when(userAuthorizationService.canCreate(auth, Roles.ADMIN)).thenReturn(false);

        assertThrows(
                AccessDeniedException.class,
                () -> userService.createUser(request, auth)
        );
    }

    @Test
    void updateUser_shouldUpdateLoginAndPassword() {
        Authentication auth = new TestingAuthenticationToken("jankow", null, "ROLE_CLIENT");
        User existing = createUser(1L, "jankow", "jan@example.com", Roles.CLIENT);
        UpdateUserRequest request = new UpdateUserRequest("jan_nowy", "newStrongPass1");

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(userAuthorizationService.canUpdate(auth, 1L)).thenReturn(true);
        when(userRepository.existsByLogin("jan_nowy")).thenReturn(false);
        when(passwordEncoder.encode("newStrongPass1")).thenReturn("newHashedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = userService.updateUser(1L, request, auth);

        assertEquals("jan_nowy", updated.getLogin());
        assertEquals("newHashedPass", updated.getPasswordHash());
        verify(userRepository).save(existing);
    }

    @Test
    void updateUser_shouldThrowConflictWhenNewLoginAlreadyExists() {
        Authentication auth = new TestingAuthenticationToken("jankow", null, "ROLE_CLIENT");
        User existing = createUser(1L, "jankow", "jan@example.com", Roles.CLIENT);
        UpdateUserRequest request = new UpdateUserRequest("zajety_login", "newStrongPass1");

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(userAuthorizationService.canUpdate(auth, 1L)).thenReturn(true);
        when(userRepository.existsByLogin("zajety_login")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateUser(1L, request, auth)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_shouldThrowConflictWhenDeletingLastAdmin() {
        Authentication auth = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");
        User admin = createUser(1L, "admin", "admin@example.com", Roles.ADMIN);

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));
        when(userAuthorizationService.canDelete(auth, 1L)).thenReturn(true);
        when(userRepository.countByRoles(Roles.ADMIN)).thenReturn(1L);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.deleteUser(1L, auth)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deleteUser_shouldDeleteClient() {
        Authentication auth = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");
        User client = createUser(2L, "client", "client@example.com", Roles.CLIENT);

        when(userRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(client));
        when(userAuthorizationService.canDelete(auth, 2L)).thenReturn(true);

        assertDoesNotThrow(() -> userService.deleteUser(2L, auth));
        verify(userRepository).delete(client);
    }

    @Test
    void changeRole_shouldThrowAccessDeniedForNonAdmin() {
        Authentication auth = new TestingAuthenticationToken("manager", null, "ROLE_MANAGER");
        User manager = createUser(2L, "manager", "manager@example.com", Roles.MANAGER);

        when(userAuthorizationService.requireCurrentUser(auth)).thenReturn(manager);

        assertThrows(
                AccessDeniedException.class,
                () -> userService.changeRole(3L, Roles.WORKER, auth)
        );
    }

    @Test
    void changeRole_shouldThrowConflictWhenDemotingLastAdmin() {
        Authentication auth = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");
        User admin = createUser(1L, "admin", "admin@example.com", Roles.ADMIN);

        when(userAuthorizationService.requireCurrentUser(auth)).thenReturn(admin);
        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countByRoles(Roles.ADMIN)).thenReturn(1L);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.changeRole(1L, Roles.MANAGER, auth)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void getAllUsers_shouldReturnAllForAdmin() {
        Authentication adminAuth = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");
        List<User> allUsers = List.of(
                createUser(1L, "admin", "a@example.com", Roles.ADMIN),
                createUser(2L, "client", "c@example.com", Roles.CLIENT)
        );

        when(userRepository.findAll()).thenReturn(allUsers);

        List<User> result = userService.getAllUsers(adminAuth);

        assertEquals(2, result.size());
        verify(userRepository).findAll();
        verify(userRepository, never()).findByRolesIn(any());
    }

    @Test
    void getAllUsers_shouldReturnOnlyClientsAndWorkersForManager() {
        Authentication managerAuth = new TestingAuthenticationToken("manager", null, "ROLE_MANAGER");
        List<User> filtered = List.of(
                createUser(2L, "client", "c@example.com", Roles.CLIENT),
                createUser(3L, "worker", "w@example.com", Roles.WORKER)
        );

        when(userRepository.findByRolesIn(List.of(Roles.CLIENT, Roles.WORKER))).thenReturn(filtered);

        List<User> result = userService.getAllUsers(managerAuth);

        assertEquals(2, result.size());
        verify(userRepository).findByRolesIn(List.of(Roles.CLIENT, Roles.WORKER));
        verify(userRepository, never()).findAll();
    }

    @Test
    void getUserById_shouldThrowNotFoundWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    private User createUser(Long id, String login, String email, Roles role) {
        User user = new User();
        user.setId(id);
        user.setLogin(login);
        user.setEmail(email);
        user.setRole(role);
        user.setPasswordHash("encoded");
        return user;
    }
}
