# ---------- Build stage (works with Maven or Gradle wrappers) ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copy everything
COPY . .

# Build (auto-detect mvnw or gradlew)
# - Skips tests for a faster container build
# - Leaves the final jar at /app/app.jar
RUN set -eux; \
  if [ -f "./mvnw" ]; then \
    ./mvnw -ntp -DskipTests package; \
    JAR="$(ls target/*.jar | head -n1)"; \
  elif [ -f "./gradlew" ]; then \
    ./gradlew -Dorg.gradle.daemon=false build -x test; \
    JAR="$(ls build/libs/*.jar | head -n1)"; \
  else \
    echo "No Maven/Gradle wrapper found (mvnw/gradlew). Add one or adjust Dockerfile." >&2; \
    exit 1; \
  fi; \
  cp "$JAR" /app/app.jar

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Reasonable defaults for containers
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+AlwaysPreTouch"
ENV TZ=UTC
EXPOSE 8080

COPY --from=build /app/app.jar /app/app.jar

# If you use Spring profiles, you can set SPRING_PROFILES_ACTIVE via docker-compose
ENTRYPOINT ["java","-jar","/app/app.jar"]
