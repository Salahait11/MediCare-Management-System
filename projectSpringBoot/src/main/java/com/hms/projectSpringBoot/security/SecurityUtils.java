package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Helpers for resource-level access checks (IDOR prevention).
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user;
    }

    public static boolean isRole(User user, Role role) {
        return user != null && user.getRole() == role;
    }

    public static boolean isPatient(User user) {
        return isRole(user, Role.PATIENT);
    }

    /** Staff can see all clinical resources; patients only own. */
    public static boolean canAccessPatientResource(User current, Long resourcePatientId) {
        if (current == null) {
            return false;
        }
        if (!isPatient(current)) {
            return true;
        }
        return resourcePatientId != null && resourcePatientId.equals(current.getId());
    }
}
