package com.dms.backend.controller;

import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.MenuResponse;
import com.dms.backend.entity.Menu;
import com.dms.backend.entity.User;
import com.dms.backend.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles menu visibility endpoints.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code GET /api/v1/menus/my} — returns the visible menu items for the
 *       authenticated user's role. Called by the frontend after login to build
 *       the sidebar dynamically.</li>
 * </ul>
 *
 * <p>Admin-facing menu management endpoints (update visibility, update metadata)
 * are added in the Admin management module (future scope).
 */
@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * Returns the visible, active menu items for the authenticated user's role.
     *
     * <p>Result is served from the {@code menus} Caffeine cache keyed by role name.
     * Frontend uses this to render the sidebar without hardcoded menu items.
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getMyMenus(
            @AuthenticationPrincipal User user) {

        String roleName = user.getRole().getName();
        List<Menu> menus = menuService.getMenusForRole(roleName);
        List<MenuResponse> response = menus.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(ApiResponse.success("Menus retrieved", response));
    }

    private MenuResponse toResponse(Menu menu) {
        return new MenuResponse(
                menu.getId(),
                menu.getName(),
                menu.getDisplayLabel(),
                menu.getPath(),
                menu.getIcon(),
                menu.getParentId(),
                menu.getDisplayOrder(),
                menu.isActive()
        );
    }
}
