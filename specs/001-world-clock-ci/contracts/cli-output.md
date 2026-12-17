# Contract: CLI output

## `WorldClock` (default main class)
Invocation: `mvn -q exec:java` | `docker run <image>` | `java -cp app.jar:lib/* WorldClock`

Output: exactly 4 log lines, Log4j pattern `%d{HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n`:
```
HH:mm:ss.SSS [main] INFO  WorldClock - Local : <formatted system-default time>
HH:mm:ss.SSS [main] INFO  WorldClock - UTC   : <formatted>
HH:mm:ss.SSS [main] INFO  WorldClock - EST   : <formatted>
HH:mm:ss.SSS [main] INFO  WorldClock - IST   : <formatted>
```
`<formatted>` = `yyyy-MM-dd HH:mm:ss z (xxx)`. All 4 lines use the same `Instant`.
Exit code: 0. Arguments: ignored.

## `HelloWorld`
Invocation: `mvn -q exec:java -Dexec.mainClass=HelloWorld` | `docker run <image> HelloWorld`
Output: one INFO line, message `Hello, World Subbu!`. Exit code 0.
