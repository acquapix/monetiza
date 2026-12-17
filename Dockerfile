FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
RUN mkdir -p /usr/src/app
WORKDIR /usr/src/app
COPY . /usr/src/app/
RUN mvn -Pprod clean package

FROM eclipse-temurin:21-alpine
RUN mkdir -p /usr/src/app
WORKDIR /usr/src/app
COPY --from=build /usr/src/app/target/monetiza.jar monetiza.jar
ENV SPRING_PROFILES_ACTIVE=prod
CMD ["java", "-jar", "monetiza.jar"]
