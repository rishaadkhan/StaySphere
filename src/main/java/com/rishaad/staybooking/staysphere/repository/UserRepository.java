package com.rishaad.staybooking.staysphere.repository;

import com.rishaad.staybooking.staysphere.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository interface for managing user entities.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by email address.
     *
     * @param email user email address
     * @return optional user matching the email address
     */
    Optional<User> findByEmail(String email);
}
