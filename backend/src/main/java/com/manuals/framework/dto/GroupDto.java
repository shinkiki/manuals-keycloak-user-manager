package com.manuals.framework.dto;

import java.util.List;

public record GroupDto(
        String id,
        String name,
        String path,
        List<GroupDto> subGroups
) {
}
