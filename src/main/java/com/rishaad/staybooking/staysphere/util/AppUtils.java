package com.rishaad.staybooking.staysphere.util;

import com.rishaad.staybooking.staysphere.entity.User;
import com.rishaad.staybooking.staysphere.exception.UnAuthorisedException;
import com.rishaad.staybooking.staysphere.security.CustomUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AppUtils {

    private AppUtils() {
    }

    /**
     * Retrieves the currently authenticated user from Spring Security context.
     *
     * @return currently authenticated application user
     */
    public static User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                instanceof CustomUserPrincipal principal)) {
            throw new UnAuthorisedException("No authenticated user found");
        }

        return principal.getUser();
    }
}
