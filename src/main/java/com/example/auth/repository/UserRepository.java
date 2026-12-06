package com.example.auth.repository;

import com.example.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data writes the SQL for this interface at runtime:
 * {@code findById}, {@code existsById}, {@code save} and more come from {@link JpaRepository}.
 */
public interface UserRepository extends JpaRepository<User, String> {
}
