package com.rishaad.staybooking.staysphere.service;

import com.rishaad.staybooking.staysphere.dto.ProfileUpdateRequestDto;
import com.rishaad.staybooking.staysphere.entity.User;

/**
 * Service interface defining user-related business operations.
 */
public interface UserService {

    /**
     * Fetches user details by identifier.
     *
     * @param id user identifier
     * @return user entity
     */
    User getUserById(Long id);

    /**
     * Updates the profile of the currently authenticated user.
     *
     * @param profileUpdateRequestDto profile update request containing the new user details
     */
    void updateProfile(ProfileUpdateRequestDto profileUpdateRequestDto);
}
