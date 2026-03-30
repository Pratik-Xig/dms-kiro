package com.dms.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for a single menu item.
 * Never exposes the entity directly.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MenuResponse {

    private Long id;
    private String name;
    private String displayLabel;
    private String path;
    private String icon;
    private Long parentId;
    private Integer displayOrder;
    private boolean active;
}
