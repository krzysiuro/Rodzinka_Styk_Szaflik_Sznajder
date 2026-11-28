package pl.agh.to.cinema.controller;

import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.service.UserService;

import java.util.List;

@RestController
@RequestMapping(path = "users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public User createUser(@RequestBody User user){
        return userService.registerUser(user);
    }

    @GetMapping()
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable long id) {
        return userService.getUserById(id);
    }

    @GetMapping("/login")
    public User getUserBylogin(@RequestParam String login) {
        return userService.getUserByLogin(login);
    }

}
