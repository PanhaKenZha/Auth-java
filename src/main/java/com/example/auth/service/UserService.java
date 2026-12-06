package com.example.auth.service;

import com.example.auth.exception.EmailTakenException;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordHasher hasher;

    public UserService(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    /**
     * Creates an account.
     *
     * @throws EmailTakenException if the email is already registered
     */
    public void register(String email, String password) {
        if (users.existsById(email)) {
            throw new EmailTakenException();
        }
        byte[] salt = hasher.newSalt();
        try {
            users.saveAndFlush(new User(email, salt, hasher.hash(password, salt)));
        } catch (DataIntegrityViolationException e) {
            // Someone registered the same email between the check above and this insert.
            throw new EmailTakenException();
        }
    }

    /**
     * Checks an email and password.
     *
     * @throws InvalidCredentialsException if the email is unknown or the password is wrong
     */
    public void authenticate(String email, String password) {
        boolean correct = users.findById(email)
                .map(user -> hasher.matches(password, user.getPasswordSalt(), user.getPasswordHash()))
                .orElseGet(() -> {
                    // Hash anyway, so an unknown email takes as long as a wrong password.
                    hasher.hash(password, new byte[PasswordHasher.SALT_BYTES]);
                    return false;
                });
        if (!correct) {
            throw new InvalidCredentialsException();
        }
    }
}
