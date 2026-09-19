package soa.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.model.User;
import soa.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // =========================
    // LOGIN
    // =========================

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        try {

            Map<String, Object> response =
                    authService.login(
                            request.getUsername(),
                            request.getPassword()
                    );

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error", e.getMessage()
                    ));
        }
    }

    // =========================
    // CREATE USER / MANAGER
    // =========================

 // =========================
 // CREATE USER / MANAGER
 // =========================

 @PostMapping("/users")
 public ResponseEntity<?> createUser(@RequestBody User user) {

     try {

         User savedUser = authService.createUser(user);

         return ResponseEntity.ok(
                 Map.of(
                         "message",
                         "Account created successfully.",
                         "userId",
                         savedUser.getId(),
                         "username",
                         savedUser.getUsername(),
                         "email",
                         savedUser.getEmail(),
                         "role",
                         savedUser.getRole()
                 )
         );

     } catch (RuntimeException e) {

         return ResponseEntity
                 .badRequest()
                 .body(Map.of(
                         "error", e.getMessage()
                 ));
     }
 }
    // =========================
    // GET ALL USERS
    // =========================

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {

        return ResponseEntity.ok(
                authService.getAllUsers()
        );
    }

    // =========================
    // GET USER BY ID
    // =========================

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {

        try {

            return ResponseEntity.ok(
                    authService.getUserById(id)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error", e.getMessage()
                    ));
        }
    }

    // =========================
    // UPDATE USER
    // =========================

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @RequestBody User user) {

        try {

            return ResponseEntity.ok(
                    authService.updateUser(id, user)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error", e.getMessage()
                    ));
        }
    }

    // =========================
    // DELETE USER
    // =========================

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Long id) {

        try {

            authService.deleteUser(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "User deleted successfully"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "error", e.getMessage()
                    ));
        }
    }

    // =========================
    // LOGIN REQUEST DTO
    // =========================

    public static class LoginRequest {

        private String username;
        private String password;

        public LoginRequest() {
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}