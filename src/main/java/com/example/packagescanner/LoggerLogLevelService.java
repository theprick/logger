package com.example.packagescanner;

import java.util.Locale;
import org.springframework.boot.actuate.logging.LoggersEndpoint;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggerConfiguration;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.ClassUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoggerLogLevelService {

    private final LoggersEndpoint loggersEndpoint;
    private final LoggingSystem loggingSystem;

    public LoggerLogLevelService(LoggersEndpoint loggersEndpoint) {
        this.loggersEndpoint = loggersEndpoint;
        this.loggingSystem = LoggingSystem.get(LoggerLogLevelService.class.getClassLoader());
    }

    public LoggerLogLevel getLogLevel(String loggerName, LoggerType type) {
        LoggersEndpoint.LoggerLevelsDescriptor loggerLevels = loggersEndpoint.loggerLevels(loggerName);
        LogLevel configuredLevel = null;
        if (loggerLevels instanceof LoggersEndpoint.SingleLoggerLevelsDescriptor singleLoggerLevels) {
            configuredLevel = toLogLevel(singleLoggerLevels.getConfiguredLevel());
        }

        return new LoggerLogLevel(
                loggerName,
                type,
                configuredLevel,
                resolveEffectiveLevel(loggerName, loggerLevels));
    }

    public LoggerLogLevel changeLogLevel(LoggerLogLevelChangeRequest request) {
        String loggerName = parseLoggerName(request);
        LogLevel logLevel = parseLogLevel(request);

        loggersEndpoint.configureLogLevel(loggerName, logLevel);
        return getLogLevel(loggerName, resolveLoggerType(request, loggerName));
    }

    private String parseLoggerName(LoggerLogLevelChangeRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Logger name is required");
        }
        return request.name().trim();
    }

    private LogLevel parseLogLevel(LoggerLogLevelChangeRequest request) {
        if (request == null || request.level() == null || request.level().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Log level is required");
        }

        try {
            return LogLevel.valueOf(request.level().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported log level: " + request.level(), ex);
        }
    }

    private LoggerType resolveLoggerType(LoggerLogLevelChangeRequest request, String loggerName) {
        if (request.type() != null) {
            return request.type();
        }
        return ClassUtils.isPresent(loggerName, LoggerLogLevelService.class.getClassLoader())
                ? LoggerType.CLASS
                : LoggerType.PACKAGE;
    }

    private LogLevel toLogLevel(String level) {
        if (level == null) {
            return null;
        }
        return LogLevel.valueOf(level);
    }

    private LogLevel resolveEffectiveLevel(
            String loggerName,
            LoggersEndpoint.LoggerLevelsDescriptor loggerLevels) {
        if (loggerLevels instanceof LoggersEndpoint.SingleLoggerLevelsDescriptor singleLoggerLevels
                && singleLoggerLevels.getEffectiveLevel() != null) {
            return toLogLevel(singleLoggerLevels.getEffectiveLevel());
        }

        String current = loggerName;
        while (current != null && !current.isBlank()) {
            LoggerConfiguration configuration = loggingSystem.getLoggerConfiguration(current);
            if (configuration != null && configuration.getEffectiveLevel() != null) {
                return configuration.getEffectiveLevel();
            }

            int lastDot = current.lastIndexOf('.');
            current = (lastDot >= 0) ? current.substring(0, lastDot) : null;
        }

        LoggerConfiguration rootConfiguration =
                loggingSystem.getLoggerConfiguration(LoggingSystem.ROOT_LOGGER_NAME);
        return (rootConfiguration != null) ? rootConfiguration.getEffectiveLevel() : null;
    }
}
