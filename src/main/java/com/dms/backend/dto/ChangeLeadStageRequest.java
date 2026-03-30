package com.dms.backend.dto;

import com.dms.backend.enums.LeadStage;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for changing lead stage.
 */
@Getter
@Setter
@NoArgsConstructor
public class ChangeLeadStageRequest {

    @NotNull(message = "Lead stage must not be null")
    private LeadStage stage;
}
