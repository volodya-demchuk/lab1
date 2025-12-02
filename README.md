# Kitchen Simulation (Threads subclass)

This project simulates a restaurant kitchen using Java threads where:
- Chefs (producers) cook orders.
- Waiters (consumers) take orders from the pickup table and serve customers.
- The pickup table has a limited capacity.

Two demos are included:
1. **Unsynchronized** version (`OrderBufferNoSync`) - shows incorrect behavior when multiple threads access a shared buffer without synchronization.
2. **Synchronized** version (`OrderBufferSync`) - correct implementation using `synchronized`, `wait()` and `notifyAll()`.

## Project layout

Standard Maven project layout:
- `src/main/java` - application sources.
- `src/test/java` - JUnit tests.
- `pom.xml` - Maven build file.

## How to run

Requirements:
- Java 17 (or newer) installed.
- Maven installed.

Build and run tests:

```bash
mvn -v          # check maven
mvn clean test  # run unit tests
```

Run the application:

```bash
mvn -q -DskipTests=true package
java -cp target/kitchen-simulation-thread-1.0-SNAPSHOT.jar com.example.kitchen.App
```

Alternatively, run directly with Maven exec plugin (if installed in your environment):

```bash
mvn -q -DskipTests=true package
java -jar target/kitchen-simulation-thread-1.0-SNAPSHOT.jar
```

(If the jar is not executable, use the classpath approach shown above.)

## Notes

- All important variables (buffer capacity, number of chefs/waiters, orders per chef, delays) are defined in `App.main` as the task requested.
- The code uses `Thread` subclasses (no `Runnable` wrappers) as requested.
- The synchronized buffer demonstrates `wait` / `notifyAll` usage and handles `InterruptedException`.
- Tests focus on the synchronized behaviour; unsynchronized behaviour is non-deterministic by design and is intended for demonstration only.

