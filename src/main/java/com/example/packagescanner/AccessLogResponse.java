package com.example.packagescanner;

import java.util.List;

public record AccessLogResponse(
        String file,
        List<String> lines) {
}
