package soa.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import soa.model.User;
import soa.repo.UserRepo;
import soa.security.JwtService;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepo userRepo,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // =========================
    // LOGIN
    // =========================

    public Map<String, Object> login(String username, String password) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        String token = jwtService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );

        Map<String, Object> response = new HashMap<>();

        response.put("token", token);
        response.put("role", user.getRole());
        response.put("email", user.getEmail());
        response.put("username", user.getUsername());
        response.put("userId", user.getId());

        return response;
    }

    // =========================
    // CREATE USER / MANAGER
    // =========================

    public User createUser(User user) {

        if (userRepo.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepo.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER");
        }

        user.setRole(user.getRole().toUpperCase());

        if (!user.getRole().equals("USER")
                && !user.getRole().equals("MANAGER")) {

            throw new RuntimeException(
                    "Only USER or MANAGER accounts can be created"
            );
        }

        if (user.getPassword() == null
                || user.getPassword().isBlank()) {

            throw new RuntimeException("Password is required");
        }

        // Encrypt password before saving
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepo.save(user);
    }

    // =========================
    // GET ALL USERS
    // =========================

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    // =========================
    // GET USER BY ID
    // =========================

    public User getUserById(Long id) {

        return userRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // =========================
    // UPDATE USER
    // =========================

    public User updateUser(Long id, User updatedUser) {

        User existingUser = getUserById(id);

        if (updatedUser.getUsername() != null
                && !updatedUser.getUsername().isBlank()) {

            existingUser.setUsername(
                    updatedUser.getUsername()
            );
        }

        if (updatedUser.getEmail() != null
                && !updatedUser.getEmail().isBlank()) {

            existingUser.setEmail(
                    updatedUser.getEmail()
            );
        }

        if (updatedUser.getPassword() != null
                && !updatedUser.getPassword().isBlank()) {

            existingUser.setPassword(
                    passwordEncoder.encode(
                            updatedUser.getPassword()
                    )
            );
        }

        if (updatedUser.getRole() != null
                && !updatedUser.getRole().isBlank()) {

            String role = updatedUser.getRole().toUpperCase();

            if (!role.equals("USER")
                    && !role.equals("MANAGER")) {

                throw new RuntimeException(
                        "Role can only be USER or MANAGER"
                );
            }

            existingUser.setRole(role);
        }

        return userRepo.save(existingUser);
    }

    // =========================
    // DELETE USER
    // =========================

    public void deleteUser(Long id) {

        User user = getUserById(id);

        // Protect initial ADMIN
        if ("ADMIN".equalsIgnoreCase(user.getRole())
                && "admin@spendwise.com"
                .equalsIgnoreCase(user.getEmail())) {

            throw new RuntimeException(
                    "Initial admin cannot be deleted");
        }

        userRepo.deleteById(id);
    }
}