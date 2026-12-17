FROM gradle:9.8.0-jdk21

WORKDIR /app

COPY . .

RUN chmod +x gradlew

CMD ["./gradlew", "run", "--no-daemon"]
