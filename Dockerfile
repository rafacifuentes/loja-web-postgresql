# Compila o WAR com Java 17 e Maven.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# Tomcat 9 implementa Servlet 4.0 / javax.servlet, conforme o projeto-base.
FROM tomcat:9.0-jdk17-temurin
COPY --from=build /app/target/loja-web-sessao.war /usr/local/tomcat/webapps/loja-web-sessao.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
