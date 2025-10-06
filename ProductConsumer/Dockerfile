FROM gradle:8.9.0-jdk17 AS build

USER root
RUN apt-get update \
 && apt-get install -y --no-install-recommends ca-certificates curl \
 && update-ca-certificates \
 && mkdir -p /home/gradle/.gradle \
 && mkdir -p /home/gradle/app \
 && chown -R gradle:gradle /home/gradle

WORKDIR /home/gradle/app
USER gradle

ENV GRADLE_USER_HOME=/home/gradle/.gradle
ENV GRADLE_OPTS="-Dhttps.protocols=TLSv1.2,TLSv1.3 -Dorg.gradle.internal.http.socketTimeout=120000 -Dorg.gradle.internal.http.connectionTimeout=120000"

COPY --chown=gradle:gradle --chmod=0755 gradlew ./gradlew
COPY --chown=gradle:gradle build.gradle settings.gradle ./
COPY --chown=gradle:gradle gradle ./gradle

RUN ./gradlew --no-daemon dependencies

COPY --chown=gradle:gradle src ./src
RUN ./gradlew build -x test --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /product-consumer
COPY --from=build /home/gradle/app/build/libs/*.jar /product-consumer/product-consumer.jar
EXPOSE 7776
ENTRYPOINT ["java","-jar","product-consumer.jar"]
