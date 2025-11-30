package com.manuals.framework.dto;

import java.util.List;

public record ClientDto(
        String id,
        String clientId,
        String name,
        String description,
        String protocol,
        Boolean enabled,
        Boolean publicClient,
        List<String> redirectUris,
        List<String> webOrigins
) {
}
