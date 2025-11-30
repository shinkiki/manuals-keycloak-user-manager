package com.manuals.framework.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record ClientRequest(
        @NotBlank(message = "Client ID is required")
        String clientId,
        
        String name,
        String description,
        Boolean enabled,
        Boolean publicClient,
        List<String> redirectUris,
        List<String> webOrigins
) {
}
