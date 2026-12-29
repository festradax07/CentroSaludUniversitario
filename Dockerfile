# Compila la API y el front, y los sirve desde el mismo Tomcat.

FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /api
COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B package -DskipTests

FROM node:22 AS front
WORKDIR /front
ENV NG_CLI_ANALYTICS=false
COPY front-end-csu/package*.json ./
RUN npm ci --no-audit --no-fund
COPY front-end-csu .
RUN npx ng build

FROM tomcat:10.1-jdk21
COPY --from=api /api/target/csu-1.0-SNAPSHOT.war webapps/csu.war
COPY --from=front /front/dist/front-end-csu/browser webapps/ROOT
RUN mv webapps/ROOT/index.csr.html webapps/ROOT/index.html
COPY docker/context.xml webapps/ROOT/META-INF/context.xml
COPY docker/rewrite.config webapps/ROOT/WEB-INF/rewrite.config
