# Logger Scanner Demo

Very simple Spring Boot + Maven example application.

## Run

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

## Endpoints

```bash
curl http://localhost:8080/api/loggers
```

It returns a JSON array of package and class logger names discovered on the runtime classpath with their configured and effective log levels, including:

- package and class loggers from this project
- package and class loggers from Maven dependency jars

```json
[
  {
    "name": "com.example.packagescanner",
    "type": "PACKAGE",
    "configuredLevel": null,
    "effectiveLevel": "INFO"
  },
  {
    "name": "com.example.packagescanner.PackageScannerApplication",
    "type": "CLASS",
    "configuredLevel": null,
    "effectiveLevel": "INFO"
  }
]
```

Change a package or class logger level at runtime:

```bash
curl -X POST http://localhost:8080/api/loggers/log-level \
  -H 'Content-Type: application/json' \
  -d '{"name":"com.example.packagescanner","type":"PACKAGE","level":"DEBUG"}'
```

Class logger example:

```bash
curl -X POST http://localhost:8080/api/loggers/log-level \
  -H 'Content-Type: application/json' \
  -d '{"name":"com.example.packagescanner.PackageScannerApplication","type":"CLASS","level":"TRACE"}'
```

Read the latest Tomcat access log lines:

```bash
curl 'http://localhost:8080/api/access-log?lines=200'
```

The access log is written under `logs/` while the app is running.
