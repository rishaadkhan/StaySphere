package com.rishaad.staybooking.staysphere.repository;

import com.rishaad.staybooking.staysphere.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing guest entities.
 */
public interface GuestRepository extends JpaRepository<Guest, Long> {
}