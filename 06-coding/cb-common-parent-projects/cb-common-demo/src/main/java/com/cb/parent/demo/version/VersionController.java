package com.cb.parent.demo.version;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 版本信息接口：GET /api/version 返回父 POM 声明版本与运行时解析版本的对照。
 */
@RestController
@RequestMapping("/api/version")
public class VersionController {

    private final VersionReportService versionReportService;

    public VersionController(VersionReportService versionReportService) {
        this.versionReportService = versionReportService;
    }

    @GetMapping
    public VersionReport version() {
        return versionReportService.current();
    }
}