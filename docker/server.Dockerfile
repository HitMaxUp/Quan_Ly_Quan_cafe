FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY client-app/pom.xml ./client-app/pom.xml
COPY shared ./shared
COPY server-app ./server-app

RUN mvn -pl server-app -am clean package dependency:copy-dependencies -DskipTests -DincludeScope=runtime

FROM maven:3.9.9-eclipse-temurin-21

WORKDIR /app

COPY --from=build /app/server-app/target/server-app.jar app.jar
COPY --from=build /app/server-app/target/dependency ./lib

EXPOSE 9000

CMD ["java", "-cp", "app.jar:lib/*", "com.brewmaster.server.ServerMain"]
