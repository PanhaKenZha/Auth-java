package com.example.auth.repository;

import com.example.auth.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Spring Data writes the SQL for this interface at runtime:
 * {@code findById}, {@code existsById}, {@code save} and more come from {@link JpaRepository}.
 */
public interface UserRepository extends JpaRepository<User, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.email = :email")
    Optional<User> findForRoleUpdate(@Param("email") String email);
}
