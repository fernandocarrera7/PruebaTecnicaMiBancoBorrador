FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
FROM eclipse-temurin:17-jre
WORKDIR /opt/app
COPY --from=build /app/target/mi-banco-quotes-0.0.1-SURE.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/opt/app/app.jar"]
