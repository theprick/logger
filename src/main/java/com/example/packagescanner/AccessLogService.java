package com.example.packagescanner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccessLogService {

    private static final int DEFAULT_LINES = 200;
    private static final int MAX_LINES = 1_000;

    private final Path logDirectory;
    private final String prefix;
    private final String suffix;

    public AccessLogService(
            @Value("${server.tomcat.accesslog.directory:logs}") String logDirectory,
            @Value("${server.tomcat.accesslog.prefix:access}") String prefix,
            @Value("${server.tomcat.accesslog.suffix:.log}") String suffix) {
        this.logDirectory = Path.of(logDirectory).toAbsolutePath().normalize();
        this.prefix = prefix;
        this.suffix = suffix;
    }

    public AccessLogResponse readLatestAccessLog(Integer requestedLines) {
        Path accessLog = findLatestAccessLog();
        return new AccessLogResponse(accessLog.getFileName().toString(), readLastLines(accessLog, limit(requestedLines)));
    }

    private Path findLatestAccessLog() {
        if (!Files.isDirectory(logDirectory)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Access log directory does not exist");
        }

        try (var paths = Files.list(logDirectory)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(this::isAccessLog)
                    .max(Comparator.comparing(this::lastModified))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No access log files found"));
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read access log directory", ex);
        }
    }

    private boolean isAccessLog(Path path) {
        String fileName = path.getFileName().toString();
        return fileName.startsWith(prefix) && fileName.endsWith(suffix);
    }

    private long lastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read access log metadata", ex);
        }
    }

    private List<String> readLastLines(Path accessLog, int lineCount) {
        ArrayDeque<String> lines = new ArrayDeque<>(lineCount);

        try (var stream = Files.lines(accessLog)) {
            stream.forEach(line -> {
                if (lines.size() == lineCount) {
                    lines.removeFirst();
                }
                lines.addLast(line);
            });
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read access log", ex);
        }

        return List.copyOf(lines);
    }

    private int limit(Integer requestedLines) {
        if (requestedLines == null) {
            return DEFAULT_LINES;
        }
        if (requestedLines < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "lines must be greater than zero");
        }
        return Math.min(requestedLines, MAX_LINES);
    }
}
