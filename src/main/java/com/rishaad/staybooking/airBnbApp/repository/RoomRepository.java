package com.rishaad.staybooking.airBnbApp.repository;

import com.rishaad.staybooking.airBnbApp.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing room entities.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {
}
