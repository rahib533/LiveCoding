FROM gradle:8.9.0-jdk17 AS build

# Root kimi hazırlanma və sahibliyin düzəldilməsi
USER root
RUN apt-get update \
 && apt-get install -y --no-install-recommends ca-certificates curl \
 && update-ca-certificates \
 && mkdir -p /home/gradle/.gradle \
 && mkdir -p /home/gradle/app \
 && chown -R gradle:gradle /home/gradle

# İş qovluğu gradle user üçün sahibləndirildikdən SONRA təyin olunur
WORKDIR /home/gradle/app

# Gradle user-ə qayıdırıq
USER gradle

ENV GRADLE_USER_HOME=/home/gradle/.gradle
ENV GRADLE_OPTS="-Dhttps.protocols=TLSv1.2,TLSv1.3 -Dorg.gradle.internal.http.socketTimeout=120000 -Dorg.gradle.internal.http.connectionTimeout=120000"

# Fayllar gradle:gradle kimi kopyalansın
COPY --chown=gradle:gradle --chmod=0755 gradlew ./gradlew
COPY --chown=gradle:gradle build.gradle settings.gradle ./
COPY --chown=gradle:gradle gradle ./gradle

# Dependlər (cache layer)
RUN ./gradlew --no-daemon dependencies

# Mənbə kodu
COPY --chown=gradle:gradle src ./src

# Build
RUN ./gradlew build -x test --no-daemon

# ---- Runtime ----
FROM eclipse-temurin:17-jre
WORKDIR /product-app
COPY --from=build /home/gradle/app/build/libs/*.jar /product-app/product-app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","product-app.jar"]
