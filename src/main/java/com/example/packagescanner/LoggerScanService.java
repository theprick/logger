package com.example.packagescanner;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import io.github.classgraph.ClassGraph;
import org.springframework.stereotype.Service;

@Service
public class LoggerScanService {

    private final LoggerLogLevelService loggerLogLevelService;

    public LoggerScanService(LoggerLogLevelService loggerLogLevelService) {
        this.loggerLogLevelService = loggerLogLevelService;
    }

    public List<LoggerLogLevel> findAllLoggers() {
        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .scan()) {
            Stream<LoggerLogLevel> packageLoggers = scanResult.getPackageInfo()
                    .getNames()
                    .stream()
                    .filter(name -> !name.isBlank())
                    .map(name -> loggerLogLevelService.getLogLevel(name, LoggerType.PACKAGE));
            Stream<LoggerLogLevel> classLoggers = scanResult.getAllClasses()
                    .getNames()
                    .stream()
                    .filter(name -> !name.isBlank())
                    .map(name -> loggerLogLevelService.getLogLevel(name, LoggerType.CLASS));

            return Stream.concat(packageLoggers, classLoggers)
                    .sorted(Comparator.comparing(LoggerLogLevel::name))
                    .toList();
        }
    }
}
