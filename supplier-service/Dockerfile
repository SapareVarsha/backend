FROM eclipse-temurin:17-jre-noble
RUN apt-get update && apt-get upgrade -y && rm -rf /var/lib/apt/lists/*
WORKDIR /app
RUN groupadd -r pharma && useradd -r -g pharma pharma
COPY --chmod=644 target/*.jar app.jar
USER pharma
EXPOSE 8084
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
