
package com.converter_rest.music.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MusicServiceImp implements MusicService {

    private static final Pattern YOUTUBE_URL = Pattern.compile(
            "^https://((www|m|music)\\.)?(youtube\\.com/watch\\?v=|youtu\\.be/)[\\w-]{11}([&?].*)?$");

    private static final int TIMEOUT_MINUTOS = 3;

    @Value("${ytdlp.path:yt-dlp}")
    private String ytdlpPath;

    @Value("${ffmpeg.location:}")
    private String ffmpegLocation;

    @Override
    public Path descargar(String url) throws IOException, InterruptedException {

        if (url == null || !YOUTUBE_URL.matcher(url).matches()) {
            throw new IllegalArgumentException("URL de YouTube no válida");
        }

        Path dir = Files.createTempDirectory("mp3-");
        Path log = dir.resolve("yt-dlp.log");
        Process proceso = null;

        try {
            List<String> cmd = new ArrayList<>();

            cmd.add(ytdlpPath);
            cmd.add("--ignore-config");
            cmd.add("--remote-components");
            cmd.add("ejs:github");
            cmd.add("--cookies");
            cmd.add(System.getProperty("user.home") + "/.config/yt-dlp/cookies.txt");
            cmd.add("--no-playlist");
            cmd.add("--no-warnings");
            cmd.add("--retries");
            cmd.add("2");
            cmd.add("--extractor-retries");
            cmd.add("2");

            cmd.add("-f");
            cmd.add("251");

            cmd.add("-x");
            cmd.add("--audio-format");
            cmd.add("mp3");
            cmd.add("--audio-quality");
            cmd.add("0");

            cmd.add("--embed-thumbnail");
            cmd.add("--embed-metadata");
            cmd.add("--convert-thumbnails");
            cmd.add("jpg");
            cmd.add("--ppa");
            cmd.add("ThumbnailsConvertor:-vf crop=ih:ih");

            cmd.add("-o");
            cmd.add(dir.resolve("%(title).150s.%(ext)s").toString());

            if (ffmpegLocation != null && !ffmpegLocation.isBlank()) {
                cmd.add("--ffmpeg-location");
                cmd.add(ffmpegLocation);
            }

            cmd.add("--");
            cmd.add(url);

            ProcessBuilder pb = new ProcessBuilder(cmd);
            
            pb.redirectErrorStream(true);
            pb.redirectOutput(log.toFile());

            proceso = pb.start();

            boolean terminado = proceso.waitFor(
                    TIMEOUT_MINUTOS, TimeUnit.MINUTES);

            if (!terminado) {
                proceso.destroyForcibly();
                proceso.waitFor();

                throw new IOException(
                        "yt-dlp superó el tiempo máximo de "
                                + TIMEOUT_MINUTOS + " minutos");
            }

            String salida = Files.exists(log)
                    ? new String(Files.readAllBytes(log), StandardCharsets.UTF_8)
                    : "";

            if (proceso.exitValue() != 0) {
                throw new IOException("yt-dlp falló:\n" + salida);
            }

            try (Stream<Path> archivos = Files.list(dir)) {
                Path mp3 = archivos
                        .filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString()
                                .toLowerCase().endsWith(".mp3"))
                        .findFirst()
                        .orElseThrow(() -> new IOException(
                                "yt-dlp terminó sin generar el MP3:\n"
                                        + salida));

                return mp3;
            }

        } catch (IOException | InterruptedException | RuntimeException e) {
            if (proceso != null && proceso.isAlive()) {
                proceso.destroyForcibly();
            }

            try {
                borrarDirectorio(dir);
            } catch (IOException limpieza) {
                e.addSuppressed(limpieza);
            }

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            throw e;
        }
    }

    @Override
    public void eliminarTemporal(Path archivo) {
        if (archivo == null) {
            return;
        }

        try {
            borrarDirectorio(archivo.getParent());
        } catch (IOException e) {
            System.err.println(
                    "No se pudieron eliminar los temporales: "
                            + e.getMessage());
        }
    }

    @Override
    public void borrarDirectorio(Path dir) throws IOException {
        if (dir == null || !Files.exists(dir)) {
            return;
        }

        try (Stream<Path> paths = Files.walk(dir)) {
            for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        }
    }
}
