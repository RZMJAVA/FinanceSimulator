package com.example.financesimulator.services;

import com.example.financesimulator.entities.User;
import com.example.financesimulator.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor

public class UserService {

    private final UserRepository userRepository;

    public User registration(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Пользователь с таким именем уже существует");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        return userRepository.save(user);
    }

    public User login(String username, String password) {
        User user = this.getUser(username);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        else throw new RuntimeException("Wrong password or username! ");
    }

    public User getUser(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException(
                "User with username " + username + " not found"
        ));
        return user;
    }

    public void deleteById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        userRepository.delete(user);
    }

    public User getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        return user;
    }

}
