package com.example.auth.authorization;

import com.example.auth.exception.NotSignedInException;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthorizationService {
    private final UserRepository users;

    public AuthorizationService(UserRepository users) {
        this.users = users;
    }

    public Role roleOf(String email) {
        if (email == null) {
            throw new NotSignedInException();
        }
        return users.findById(email).map(User::getRole).orElseThrow(NotSignedInException::new);
    }

    public void require(String email, Permission permission) {
        if (!roleOf(email).allows(permission)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Permission denied.");
        }
    }
}
