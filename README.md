# MuggleFlix Auth Service
Spring Boot starter backend for MuggleFlix authentication and future API modules.

## Tech Stack
- Java 17
- Spring Boot 4
- Maven Wrapper (`./mvnw`)

## Prerequisites
- JDK 17 installed

Verify Java:
```bash
java -version
```

Verify Maven wrapper is also using Java 17+:
```bash
./mvnw -v
```

## Run the Project (Development)
Use the Maven wrapper from the project root:

```bash
./mvnw spring-boot:run
```

By default, Spring Boot runs on:
- `http://localhost:8080`

If you get `release version 17 not supported`, Maven is using an older JDK.
Set `JAVA_HOME` to a JDK 17+ path, then run again:

```bash
export JAVA_HOME=/path/to/jdk-17-or-newer
export PATH=$JAVA_HOME/bin:$PATH
./mvnw spring-boot:run
```

## Build the Project
```bash
./mvnw clean package
```

## Run the Built JAR
After build, run:

```bash
java -jar target/muggleFlix-0.0.1-SNAPSHOT.jar
```

## Run Tests
```bash
./mvnw test
```
