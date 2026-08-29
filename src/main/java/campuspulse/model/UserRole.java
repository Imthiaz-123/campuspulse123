package campuspulse.model;

/**
 * The three roles supported by CampusPulse.
 *
 * Wardens are treated as STAFF — there is no separate WARDEN role.
 *
 * Permission rules enforced across the app:
 *   ADMIN   — full administrative access.
 *   STAFF   — staff-related management features.
 *   STUDENT — read-only access; cannot modify, delete, approve or manage data.
 */
public enum UserRole {
    ADMIN,
    STAFF,
    STUDENT
}
