FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

FROM tomcat:9-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/alfa-front-1.0-SNAPSHOT.war /usr/local/tomcat/webapps/alfa-front.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
