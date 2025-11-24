# Spring Boot RESTful API for Todos and Assignees

> A Spring Boot-based RESTful API for managing todos and their assignees.
> The API supports creating, updating, deleting, and retrieving todos and assignees.
> It exposes REST resources at <http://localhost:8080/api/v1/>.
> See the list of resources in the Swagger UI (<http://localhost:8080/swagger-ui>) or OpenAPI documentation as JSON (<http://localhost:8080/api-docs>).

## Features
- CRUD operations for todos and assignees.
- Validation for input fields using JSR-303 annotations.
- Date serialization for efficient timestamp handling.
- Swagger UI integration for API documentation.
- CORS support for cross-origin requests.

## Prerequisites

> Before you start, ensure that you have the following installed:

- [Install a JDK](https://www.oracle.com/de/java/technologies/downloads/) in at least version 21.
- Make sure that `JAVA_HOME` is set correctly to the root directory of your JDK.
- Install and start a local [MariaDB server](https://mariadb.org/download/).
  You can instead use the [docker-compose.yml](../docker-compose.yml). If necessary,
  update the [API configuration file](src/main/resources/application.properties) with your database port
  (default is `3306`) and credentials (default is `root`:`root`)


## Build and Run the Application

In case you installed the JDK locally, you can use the Windows Terminal / bash to execute commands:

```bash
# build and package executable --> appears in target/rest-api.jar
./mvnw clean install

# execute tests only
./mvnw test

# generate test coverage report (execute tests first) --> appears in target/site/jacoco/index.html
./mvnw jacoco:report

# build and package executable without running tests
./mvnw clean install -DskipTests

# run the created JAR file
java -jar ./target/rest-api.jar

# for development: build and run in live-reload mode (rebuild on save)
./mvnw spring-boot:run
```


## Documentation

- General references: <https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle>
- Application properties: <https://docs.spring.io/spring-boot/docs/current/reference/html/appendix-application-properties.html>
