# Music Converter — REST API

REST API developed with **Java and Spring Boot** to download and convert audio from YouTube videos to MP3 format. The project is prepared for deployment to **Apache Tomcat** as a WAR file and integration with a frontend application.

## Technologies

- Java 17
- Spring Boot
- Spring Web
- Apache Tomcat 10.1 or a compatible version supporting Jakarta Servlet
- **yt-dlp** for extracting audio from videos
- **FFmpeg** for converting audio to MP3

> The Tomcat version must be compatible with the Spring Boot version and the dependencies used by the project. The application must be packaged as a WAR for external deployment.

## How It Works

1. The frontend sends a YouTube video URL to the API.
2. The backend validates the URL format.
3. `yt-dlp` downloads and extracts the audio.
4. FFmpeg converts the audio to MP3 using the highest quality setting.
5. The video thumbnail and metadata are embedded when possible.
6. The API returns the MP3 file to the client.
7. Temporary files are deleted after the response is processed.

The conversion process has a maximum execution time of three minutes, and playlist downloads are disabled.

## API Endpoints

### Download Audio as MP3

**Method:** `POST`

**Endpoint:** `/api/download/mp3`

**Content-Type:** `application/json`

Example request:

```json
{
  "url": "https://www.youtube.com/watch?v=XXXXXXXXXXX"
}
```

Successful response:

- HTTP status: `200 OK`
- Binary content containing the MP3 file
- Content type: `audio/mpeg`
- `Content-Disposition` header to download the file using its filename

Example using `curl`:

```bash
curl -X POST "http://localhost:8080/music/api/download/mp3" \
  -H "Content-Type: application/json" \
  -d "{\"url\":\"https://www.youtube.com/watch?v=XXXXXXXXXXX\"}" \
  --output song.mp3
```

The full URL depends on the context path assigned by Tomcat.

If the WAR file is named `music-0.0.1-SNAPSHOT.war`, the endpoint will normally be:

```text
http://localhost:8080/music-0.0.1-SNAPSHOT/api/download/mp3
```

If the application is deployed under the `/music` context path, the endpoint will be:

```text
http://localhost:8080/music/api/download/mp3
```

## Configuration

The main settings are defined in `application.properties`:

```properties
spring.application.name=music

api.cancion.mp3=/api/download/mp3

ytdlp.path=C:/path/to/yt-dlp.exe
ffmpeg.location=C:/path/to/ffmpeg/bin
```

### yt-dlp

The `ytdlp.path` property specifies the location of the `yt-dlp` executable.

### FFmpeg

The `ffmpeg.location` property specifies the directory containing the FFmpeg executables required for audio conversion.

**Important:** these paths must match the operating system and directory structure of the server. Windows paths will not work on Linux.

For deployment to different environments, avoid committing machine-specific paths to the repository. Use environment variables or external configuration instead.

## Deployment to Apache Tomcat

The project is prepared to run as a Java web application using a WAR file.

### 1. Configure WAR packaging

In `pom.xml`, set the packaging type to:

```xml
<packaging>war</packaging>
```

The Tomcat dependency must use the `provided` scope, according to the Spring Boot version and dependency configuration.

The main Spring Boot application class must extend `SpringBootServletInitializer` and override `configure()` to support deployment to an external servlet container.

### 2. Build the WAR file

Run the following command from the project root on Windows:

```powershell
.\mvnw.cmd clean package
```

The generated file will normally be located at:

```text
target/music-0.0.1-SNAPSHOT.war
```

### 3. Deploy the application

Copy the WAR file into the Tomcat `webapps` directory:

```text
apache-tomcat/
└── webapps/
    └── music-0.0.1-SNAPSHOT.war
```

Start or restart Tomcat and check the server logs to verify that the application has deployed successfully.

### 4. Test the API

With Tomcat running on port `8080`, use the endpoint corresponding to the deployed WAR context:

```text
http://localhost:8080/music-0.0.1-SNAPSHOT/api/download/mp3
```

The endpoint requires a `POST` request with a JSON body. Opening the URL directly in a browser will not perform a conversion.

## Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com/converter_rest/music/
    │       ├── controller/
    │       │   └── MusicController.java
    │       └── service/
    │           ├── MusicService.java
    │           └── MusicServiceImp.java
    └── resources/
        └── application.properties
```

- **MusicController:** handles incoming requests, returns the MP3 file, and triggers temporary-file cleanup.
- **MusicService:** defines the service operations.
- **MusicServiceImp:** validates YouTube URLs, executes `yt-dlp`, configures FFmpeg, and manages temporary files.

## Security and Usage Notes

- Protect the API with authentication if it is accessible outside a trusted private network.
- Do not commit credentials or personal machine-specific paths to the repository.
- `yt-dlp` may temporarily stop working if YouTube changes its access mechanisms or limits automated requests.
- Use the application in compliance with copyright laws and the applicable terms for downloaded content.

## Author

Personal project developed to practise Java, Spring Boot, REST APIs, multimedia processing, and deployment to Apache Tomcat.
