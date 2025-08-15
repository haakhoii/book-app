FROM openjdk:17-alpine

COPY target/identity-service-0.0.1-SNAPSHOT.jar identity-service.jar
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "identity-service.jar"]
