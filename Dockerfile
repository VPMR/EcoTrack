FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY src ./src
COPY web ./web

RUN mkdir -p data out

RUN javac --add-modules jdk.httpserver \
    -d out src/Main.java src/CarbonCalculator.java

EXPOSE 8080

CMD ["java", "--add-modules", "jdk.httpserver", "-cp", "out", "Main"]