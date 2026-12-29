FROM gradle:9.8.0-jdk25

WORKDIR /app

COPY . .

RUN chmod +x gradlew

CMD ["./gradlew", "runRest", "--no-daemon"]
