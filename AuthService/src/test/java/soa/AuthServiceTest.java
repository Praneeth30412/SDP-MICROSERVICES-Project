
package soa;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import soa.service.AuthService;
import soa.model.User;
import soa.repo.UserRepo;
import soa.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("praneeth");
        user.setEmail("praneeth@spendwise.com");
        user.setPassword("encodedPassword");
        user.setRole("USER");
    }

    // Test 1: Successful login
    @Test
    void testLoginSuccess() {

        when(userRepo.findByUsername("praneeth"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("user123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken(
                1L, "praneeth",
                "praneeth@spendwise.com", "USER"))
                .thenReturn("mock-jwt-token");

        var response = authService.login("praneeth", "user123");

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.get("token"));
        assertEquals("USER", response.get("role"));
        assertEquals("praneeth", response.get("username"));

        verify(userRepo).findByUsername("praneeth");
    }

    // Test 2: Invalid username
    @Test
    void testLoginInvalidUsername() {

        when(userRepo.findByUsername("wronguser"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login("wronguser", "password")
        );

        assertEquals(
                "Invalid username or password",
                exception.getMessage()
        );
    }

    // Test 3: Invalid password
    @Test
    void testLoginInvalidPassword() {

        when(userRepo.findByUsername("praneeth"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongpassword", "encodedPassword"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login("praneeth", "wrongpassword")
        );

        assertEquals(
                "Invalid username or password",
                exception.getMessage()
        );
    }

    // Test 4: Successfully create USER
    @Test
    void testCreateUserSuccess() {

        User newUser = new User();
        newUser.setUsername("employee2");
        newUser.setEmail("employee2@spendwise.com");
        newUser.setPassword("user123");
        newUser.setRole("USER");

        when(userRepo.existsByUsername("employee2"))
                .thenReturn(false);

        when(userRepo.existsByEmail("employee2@spendwise.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("user123"))
                .thenReturn("encodedPassword");

        when(userRepo.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = authService.createUser(newUser);

        assertNotNull(savedUser);
        assertEquals("employee2", savedUser.getUsername());
        assertEquals("USER", savedUser.getRole());
        assertEquals("encodedPassword", savedUser.getPassword());

        verify(userRepo).save(any(User.class));
    }

    // Test 5: Duplicate username
    @Test
    void testCreateUserDuplicateUsername() {

        User newUser = new User();
        newUser.setUsername("praneeth");
        newUser.setEmail("new@spendwise.com");
        newUser.setPassword("user123");
        newUser.setRole("USER");

        when(userRepo.existsByUsername("praneeth"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.createUser(newUser)
        );

        assertEquals("Username already exists", exception.getMessage());

        verify(userRepo, never()).save(any(User.class));
    }
}
