
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

# Copy Maven mirror configuration
COPY settings.xml /root/.m2/settings.xml

# Copy backend project files
COPY backend/pom.xml backend/pom.xml
COPY backend/src backend/src

# Build using the configured Maven mirror
RUN mvn -f backend/pom.xml clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/backend/target/turfx-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-jar", "app.jar"]
