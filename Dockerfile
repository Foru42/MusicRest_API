#
#FROM maven:3.9-eclipse-temurin-17 AS build
#
#WORKDIR /app
#COPY pom.xml .
#COPY src ./src
#
#RUN mvn clean package -DskipTests
#
#FROM eclipse-temurin:17-jre
#    
#RUN apt-get update \
#    && apt-get install -y --no-install-recommends \
#       python3 python3-venv ffmpeg ca-certificates curl unzip \
#    && rm -rf /var/lib/apt/lists/*
#
## Instalar Deno para resolver los desafíos JavaScript de YouTube
#RUN curl -fsSL https://deno.land/install.sh | sh
#
#ENV PATH="/root/.deno/bin:${PATH}"
#
## Instalar yt-dlp y sus dependencias EJS
#RUN python3 -m venv /opt/yt-dlp-venv \
#    && /opt/yt-dlp-venv/bin/pip install --no-cache-dir --upgrade "yt-dlp[default]" \
#    && /opt/yt-dlp-venv/bin/yt-dlp --version \
#    && deno --version \
#    && ffmpeg -version
#
#ENV YTDLP_PATH=/opt/yt-dlp-venv/bin/yt-dlp
#ENV FFMPEG_LOCATION=/usr/bin
#
#WORKDIR /app
#COPY --from=build /app/target/*.jar app.jar
#
#ENV PORT=9090
#EXPOSE 9090
#
#ENTRYPOINT ["java", "-jar", "/app/app.jar"]
