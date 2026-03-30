package com.dms.backend.enums;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Enumeration of all pre-registered frontend route paths that may be referenced
 * by a {@link com.dms.backend.entity.Menu} record.
 *
 * <p>Admin can control visibility, display order, label, and active flag of any
 * menu item whose path is listed here. Admin may NOT create a menu item with a
 * path that is not in this enum — doing so would create a phantom route that
 * the frontend cannot render.
 *
 * <p>Adding a new module requires a developer to:
 * <ol>
 *   <li>Register the route in the frontend router</li>
 *   <li>Add the path to this enum</li>
 *   <li>Create the {@code Menu} record (via seed or API)</li>
 * </ol>
 * Only then can Admin control its visibility without further code changes.
 */
public enum AllowedMenuPaths {

    // -------------------------------------------------------------------------
    // Foundation modules (registered in this phase)
    // -------------------------------------------------------------------------

    DASHBOARD("/dashboard"),
    USERS("/users"),
    DEALERS("/dealers"),
    ROLES("/roles"),
    MENUS("/menus"),
    CODE_MASTER("/code-master"),
    AUDIT_LOGS("/audit-logs"),

    // -------------------------------------------------------------------------
    // Sales workflow modules (registered when those modules are implemented)
    // -------------------------------------------------------------------------

    EMPLOYEES("/employees"),
    CUSTOMERS("/customers"),
    LEADS("/leads"),
    ENQUIRIES("/enquiries"),
    TEST_DRIVES("/test-drives"),
    QUOTATIONS("/quotations"),
    BOOKINGS("/bookings"),
    INSURANCE("/insurance"),
    EXCHANGE("/exchange"),
    INVENTORY("/inventory"),

    // -------------------------------------------------------------------------
    // Analytics modules
    // -------------------------------------------------------------------------

    ANALYTICS_SYSTEM("/analytics/system"),
    ANALYTICS_DEALER("/analytics/dealer"),
    ANALYTICS_PERSONAL("/analytics/personal");

    private final String path;

    AllowedMenuPaths(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    /** Returns the set of all allowed path strings for fast membership checks. */
    public static final Set<String> ALL_PATHS = Arrays.stream(values())
            .map(AllowedMenuPaths::getPath)
            .collect(Collectors.toUnmodifiableSet());

    /** Returns {@code true} if the given path is a pre-registered frontend route. */
    public static boolean isAllowed(String path) {
        return ALL_PATHS.contains(path);
    }
}
