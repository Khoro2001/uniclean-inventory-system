# Build the WAR, then run it on Tomcat 10.1 (Jakarta Servlet 6).
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
RUN mvn -B -q package -DskipTests

FROM tomcat:10.1-jre21
# Turn off Tomcat's shutdown port (8005) so hosts that scan for open ports (Render) only find the app on 8080.
RUN rm -rf /usr/local/tomcat/webapps/* \
 && sed -i 's/port="8005"/port="-1"/' /usr/local/tomcat/conf/server.xml
COPY --from=build /src/target/uniclean.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
# Listen on the port the host asks for (Render sets PORT), 8080 otherwise.
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
