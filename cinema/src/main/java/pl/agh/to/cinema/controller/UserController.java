package pl.agh.to.cinema.controller;

import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.security.core.Authentication;
import pl.agh.to.cinema.dto.ChangeRoleRequest;
import jakarta.validation.Valid;
import pl.agh.to.cinema.dto.CreateUserRequest;
import pl.agh.to.cinema.dto.UpdateUserRequest;

import java.util.List;

@RestController
@RequestMapping(path = "users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public User createUser(@Valid @RequestBody CreateUserRequest request){
        return userService.registerUser(request);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public User createPrivilegedUser(
            @Valid @RequestBody CreateUserRequest request,
            Authentication authentication
    ) {
        return userService.createUser(request, authentication);
    }

    @GetMapping()
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<User> getAllUsers(Authentication authentication) {
        return userService.getAllUsers(authentication);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@userAuthorizationService.canRead(authentication, #id)")
    public User getUserById(@PathVariable long id) {
        return userService.getUserById(id);
    }

    @GetMapping("/login")
    @PreAuthorize("@userAuthorizationService.canReadByLogin(authentication, #login)")
    public User getUserByLogin(@RequestParam String login) {
        return userService.getUserByLogin(login);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@userAuthorizationService.canUpdate(authentication, #id)")
    public User updateUser(
            @PathVariable("id") @P("id") long id,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        return userService.updateUser(id, request, authentication);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@userAuthorizationService.canDelete(authentication, #id)")
    public void deleteUser(
            @PathVariable("id") @P("id") long id,
            Authentication authentication) {

        userService.deleteUser(id, authentication);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public User changeRole(
            @PathVariable("id") long id,
            @Valid @RequestBody ChangeRoleRequest request,
            Authentication authentication) {

        return userService.changeRole(id, request.role(), authentication);
    }
}
