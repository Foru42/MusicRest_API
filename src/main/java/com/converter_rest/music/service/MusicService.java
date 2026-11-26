package com.converter_rest.music.service;

import java.io.IOException;
import java.nio.file.Path;

public interface MusicService {
    Path descargar(String url) throws IOException, InterruptedException;
    void eliminarTemporal(Path archivo);
    void borrarDirectorio(Path dir) throws IOException;
}
