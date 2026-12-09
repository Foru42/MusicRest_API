# Music Converter — REST API

REST API developed with **Java and Spring Boot** to download and convert audio from YouTube videos to MP3 format.

The application uses **yt-dlp** to extract audio, **Deno and yt-dlp EJS components** to support YouTube's JavaScript-based extraction, and **FFmpeg** to convert audio and embed metadata.

YouTube may require authentication cookies to access videos. For this reason, the API supports a user-provided `cookies.txt` file stored securely in the server environment.

## Technologies

- Java 17+
- Spring Boot
- Spring Web
- Maven
- [yt-dlp](https://github.com/yt-dlp/yt-dlp) — YouTube extraction
- [Deno](https://deno.com/) — JavaScript runtime required by the extraction components
- [yt-dlp EJS](https://github.com/yt-dlp/yt-dlp-ejs) — YouTube JavaScript extraction support
- [FFmpeg](https://ffmpeg.org/) — Audio conversion and metadata processing

## How It Works

1. The client sends a YouTube video URL to the API.
2. The backend validates the URL.
3. `yt-dlp` processes the video using the configured cookies when authentication is required.
4. The EJS components and Deno provide the JavaScript support required by YouTube extraction.
5. FFmpeg converts the extracted audio to MP3.
6. The application embeds the available metadata and thumbnail when supported by the video and the configured options.
7. The API returns the generated MP3 file.
8. Temporary files are cleaned up after processing.

**Important:** YouTube may restrict automated requests, require authentication, or change its extraction mechanisms. Valid cookies do not guarantee that every video will be downloadable.

## Requirements

Before running the API, make sure the environment has:

- Java and Maven, or the project's Maven Wrapper.
- `yt-dlp` installed and accessible to the application.
- Deno installed and accessible to `yt-dlp`.
- FFmpeg installed and accessible to the application.
- A valid YouTube `cookies.txt` file if the requested videos require authentication.

Check the installed tools:

```bash
java -version
yt-dlp --version
deno --version
ffmpeg -version
```

The executable paths and configuration must match the operating system where the API runs.

## YouTube Cookies Configuration

YouTube may block automated downloads with errors such as `Sign in to confirm you're not a bot`, `HTTP Error 403`, or `Requested format is not available`.

To support authenticated extraction, the API uses a `cookies.txt` file exported from your own signed-in YouTube browser session.

### 1. Create `cookies.txt` in the project root

In the root directory of this repository (`/workspaces/MusicRest_API`), create a file named:

```text
cookies.txt
```

Paste the complete contents of your exported YouTube cookies file into it. The file must use the **Netscape HTTP Cookie File** format, not JSON.

Your project directory should temporarily look like this:

```text
/workspaces/MusicRest_API/
├── cookies.txt
├── pom.xml
├── src/
└── ...
```

### 2. Move the cookies into secure storage

The project includes a script named actualizar-cookies.sh to automate this operation.

Run the following command in the Codespaces terminal:

```bash
bash /workspaces/MusicRest_API/actualizar-cookies.sh
```

The script moves cookies.txt to:

```text
~/.config/yt-dlp/cookies.txt
```

It also creates the destination directory and applies restrictive file permissions.

Expected output:

```text
Cookies actualizadas correctamente.
Ubicación: /home/codespace/.config/yt-dlp/cookies.txt
```

### 3. Verify the cookies

Test the configuration with:

```bash
yt-dlp -v \
  --remote-components ejs:github \
  --cookies "$HOME/.config/yt-dlp/cookies.txt" \
  -F "https://www.youtube.com/watch?v=VIDEO_ID"
```

Replace `VIDEO_ID` with the ID of the YouTube video you want to test.

If the command lists the video's available formats, yt-dlp has successfully processed the request. This does not guarantee that every video will be accessible or that format 251 will always be available.

### 4. Using cookies in the Java API

The Java service must pass the following option to yt-dlp when downloading audio:

```text
--cookies /home/codespace/.config/yt-dlp/cookies.txt
```

For portability, use `$HOME/.config/yt-dlp/cookies.txt` as the configured path or resolve it from the user's home directory in Java. Ensure that the actual command built by `MusicServiceImp` includes the cookies option.

### 5. Updating cookies

When the cookies expire or YouTube starts rejecting requests:

1. Create a new `cookies.txt` in `/workspaces/MusicRest_API`.
2. Paste the newly exported cookie contents into it.
3. Run the `mkdir`, `mv`, and `chmod` commands above again.

## API Endpoints

### Download Audio as MP3

**Method:** `POST`

**Endpoint:** `/api/download/mp3`

**Content-Type:** `application/json`

#### Request

```json
{
  "url": "https://www.youtube.com/watch?v=XXXXXXXXXXX"
}
```

#### Successful response

- HTTP status: `200 OK`
- Content type: `audio/mpeg`
- Binary response containing the generated MP3
- `Content-Disposition` header to suggest a download filename

#### Example using curl

```bash
curl -X POST "http://localhost:8080/api/download/mp3" \
  -H "Content-Type: application/json" \
  -d '{"url":"https://www.youtube.com/watch?v=XXXXXXXXXXX"}'
```

Replace the example video URL with the URL you want to process.

Opening the endpoint directly in a browser will not trigger a conversion because the API expects a `POST` request with a JSON body.

## Configuration

Application settings are defined in `application.properties` and the relevant service configuration.

Typical settings include:

```properties
spring.application.name=music

api.cancion.mp3=/api/download/mp3

ytdlp.path=/usr/bin/yt-dlp
ffmpeg.location=/usr/bin
```

These paths are examples for a Linux environment. Adjust them to match the actual installation.

The cookie file should be configured using the property already supported by the Java service, or through an environment variable if the project has been configured to read one. For example, the intended Linux cookie location is:

```text
/home/codespace/.config/yt-dlp/cookies.txt
```

Do not assume that adding a new property alone enables cookie support: the Java code must pass that property to the `yt-dlp` process.

Avoid committing local machine-specific paths or secrets to the repository.

### 5. Start the Spring Boot application

From the project root, run:
```text
./mvnw spring-boot:run
```

## Troubleshooting

| Error | Possible cause or action |
|---|---|
| `Sign in to confirm you're not a bot` | Check whether the cookie file is valid, accessible, and passed to yt-dlp. |
| `Requested format is not available` | Run `yt-dlp -F` with the same cookies and EJS options to inspect available formats. |
| `HTTP Error 403` | YouTube may be rejecting the request or the cookies may be invalid. Check the verbose output. |
| `yt-dlp` cannot find Deno or EJS components | Check the Deno installation and the `--remote-components ejs:github` configuration. |
| `Cannot run program` | Verify the executable path and permissions for yt-dlp or FFmpeg. |
| MP3 has no thumbnail | Check that the service enables thumbnail embedding and that the required image-conversion tools are available. |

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

- **MusicController:** receives API requests, returns the MP3 response, and handles temporary-file cleanup.
- **MusicService:** defines the music-processing service operations.
- **MusicServiceImp:** validates YouTube URLs, executes yt-dlp, configures FFmpeg, and manages temporary files.

## Security and Usage Notes

- Never commit `cookies.txt`, authentication tokens, or other credentials to GitHub.
- Store cookies outside the repository and restrict file permissions.
- Use API authentication and request limits if the service is exposed publicly.
- Avoid logging cookies, authorization headers, or other sensitive information.
- Cookies may expire and must be refreshed when necessary.
- Respect copyright laws and the applicable terms for downloaded content.

## Author

Personal project developed to practise Java, Spring Boot, REST APIs, YouTube audio extraction, and multimedia processing.
