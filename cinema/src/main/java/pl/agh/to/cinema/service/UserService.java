package pl.agh.to.cinema.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.model.User;
import pl.agh.to.cinema.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("User with email already exists");
        }
        if (userRepository.existsByLogin(user.getLogin())) {
            throw new IllegalArgumentException("User with login already exists");
        }

        if (user.getRole() == null) {
            user.setRole(Roles.CLIENT);
        }

        // TODO: zahashowac haslo
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with id: " + id + " not found"));
    }

    public User getUserByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("User with login: " + login + " not found"));
    }


}
