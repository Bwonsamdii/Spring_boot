package com.bwonsamdii.springboot.user;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse create(UserRequest request) {
        String email = normalizeEmail(request.email());
        ensureUnique(email, request.username(), null);

        User user = new User(email, request.username().trim(), passwordEncoder.encode(request.password()));
        return UserResponse.from(repository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return repository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(getUser(id));
    }

    public UserResponse replace(Long id, UserRequest request) {
        User user = getUser(id);
        String email = normalizeEmail(request.email());
        String username = request.username().trim();
        ensureUnique(email, username, id);

        user.update(email, username, passwordEncoder.encode(request.password()));
        return UserResponse.from(repository.save(user));
    }

    public void delete(Long id) {
        repository.delete(getUser(id));
    }

    private User getUser(Long id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private void ensureUnique(String email, String username, Long ignoredId) {
        boolean emailExists = ignoredId == null
                ? repository.existsByEmailIgnoreCase(email)
                : repository.existsByEmailIgnoreCaseAndIdNot(email, ignoredId);
        if (emailExists) {
            throw new DuplicateUserException("email");
        }

        boolean usernameExists = ignoredId == null
                ? repository.existsByUsernameIgnoreCase(username)
                : repository.existsByUsernameIgnoreCaseAndIdNot(username, ignoredId);
        if (usernameExists) {
            throw new DuplicateUserException("username");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
