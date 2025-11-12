FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Install OpenSSL for JWT key generation
RUN apt-get update && apt-get install -y openssl && rm -rf /var/lib/apt/lists/*

COPY pom.xml .
COPY src ./src

# Generate JWT keys if they don't exist and configure application.properties
RUN if [ ! -f src/main/resources/privateKey.pem ]; then \
    echo "Generating JWT keys..." && \
    openssl genrsa -out src/main/resources/privateKey.pem 2048 && \
    openssl rsa -in src/main/resources/privateKey.pem -pubout -out src/main/resources/publicKey.pem && \
    echo "JWT keys generated successfully" && \
    echo "" >> src/main/resources/application.properties && \
    echo "# Auto-configured JWT keys (generated during Docker build)" >> src/main/resources/application.properties && \
    echo "smallrye.jwt.sign.key.location=classpath:/privateKey.pem" >> src/main/resources/application.properties && \
    echo "mp.jwt.verify.publickey.location=classpath:/publicKey.pem" >> src/main/resources/application.properties; \
    else \
    echo "JWT keys already exist, skipping generation"; \
    fi

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/quarkus-app/lib/ /app/lib/
COPY --from=build /app/target/quarkus-app/*.jar /app/
COPY --from=build /app/target/quarkus-app/app/ /app/app/
COPY --from=build /app/target/quarkus-app/quarkus/ /app/quarkus/

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]

