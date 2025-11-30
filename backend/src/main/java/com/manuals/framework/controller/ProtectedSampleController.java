package com.manuals.framework.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/protected")
public class ProtectedSampleController {

    @GetMapping("/reports")
    @PreAuthorize("@authz.hasPermission(authentication, 'api.reports.view', T(com.manuals.framework.entity.Action).READ)")
    public Map<String, Object> reports() {
        return Map.of(
                "resourceKey", "api.reports.view",
                "status", "OK"
        );
    }

    @GetMapping("/admin-tools")
    @PreAuthorize("@authz.hasPermission(authentication, 'feature.admin.tools', T(com.manuals.framework.entity.Action).MANAGE)")
    public Map<String, Object> adminTools() {
        return Map.of(
                "resourceKey", "feature.admin.tools",
                "status", "OK"
        );
    }
}
