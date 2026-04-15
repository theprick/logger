package com.example.packagescanner;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccessLogController {

    private final AccessLogService accessLogService;

    public AccessLogController(AccessLogService accessLogService) {
        this.accessLogService = accessLogService;
    }

    @GetMapping("/api/access-log")
    public AccessLogResponse getAccessLog(@RequestParam(required = false) Integer lines) {
        return accessLogService.readLatestAccessLog(lines);
    }
}
