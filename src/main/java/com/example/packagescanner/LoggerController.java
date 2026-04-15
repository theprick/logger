package com.example.packagescanner;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loggers")
public class LoggerController {

    private final LoggerScanService loggerScanService;
    private final LoggerLogLevelService loggerLogLevelService;

    public LoggerController(
            LoggerScanService loggerScanService,
            LoggerLogLevelService loggerLogLevelService) {
        this.loggerScanService = loggerScanService;
        this.loggerLogLevelService = loggerLogLevelService;
    }

    @GetMapping
    public List<LoggerLogLevel> getLoggers() {
        return loggerScanService.findAllLoggers();
    }

    @PostMapping("/log-level")
    public LoggerLogLevel changeLogLevel(@RequestBody LoggerLogLevelChangeRequest request) {
        return loggerLogLevelService.changeLogLevel(request);
    }
}
