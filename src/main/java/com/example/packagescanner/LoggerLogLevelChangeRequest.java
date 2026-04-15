package com.example.packagescanner;

public record LoggerLogLevelChangeRequest(
        String name,
        LoggerType type,
        String level) {
}
