package com.accenture.franchise.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBranchRequest(
        @NotBlank(message = "Branch name is required")
        String name
) {
}
