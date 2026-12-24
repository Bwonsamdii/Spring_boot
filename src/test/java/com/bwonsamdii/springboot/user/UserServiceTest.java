package com.bwonsamdii.springboot.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    private PasswordEncoder passwordEncoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        passwordEncoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        service = new UserService(repository, passwordEncoder);
    }

    @Test
    void createStoresPasswordHashAndReturnsOnlyPublicFields() {
        when(repository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });

        UserResponse response = service.create(
                new UserRequest("  USER@example.com ", "Example.User", "secret-password"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        User saved = captor.getValue();
        assertTrue(passwordEncoder.matches("secret-password", saved.getPasswordHash()));
        assertNotEquals("secret-password", saved.getPasswordHash());
        assertEquals("user@example.com", response.email());
        assertEquals("Example.User", response.username());
        assertEquals(1L, response.id());
    }

    @Test
    void createRejectsDuplicateEmailWithoutSaving() {
        when(repository.existsByEmailIgnoreCase("user@example.com")).thenReturn(true);

        assertThrows(DuplicateUserException.class,
                () -> service.create(new UserRequest("USER@example.com", "Example.User", "secret-password")));

        verify(repository, never()).save(any(User.class));
    }

    @Test
    void createRejectsDuplicateUsernameWithoutSaving() {
        when(repository.existsByUsernameIgnoreCase("Example.User")).thenReturn(true);

        assertThrows(DuplicateUserException.class,
                () -> service.create(new UserRequest("user@example.com", "Example.User", "secret-password")));

        verify(repository, never()).save(any(User.class));
    }
}
