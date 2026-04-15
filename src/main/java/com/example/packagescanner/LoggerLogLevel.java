package com.example.packagescanner;

import org.springframework.boot.logging.LogLevel;

public record LoggerLogLevel(
        String name,
        LoggerType type,
        LogLevel configuredLevel,
        LogLevel effectiveLevel) {
}
