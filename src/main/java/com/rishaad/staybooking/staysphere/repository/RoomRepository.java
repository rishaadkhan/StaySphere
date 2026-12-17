package com.rishaad.staybooking.staysphere.repository;

import com.rishaad.staybooking.staysphere.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing room entities.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {
}
