# Music Converter — API

API REST desarrollada con **Java y Spring Boot** para descargar y convertir el audio de vídeos de YouTube a formato MP3. El proyecto está preparado para desplegarse en **Apache Tomcat** como archivo WAR y utilizarse desde una aplicación frontend.

## Tecnologías

- Java 17
- Spring Boot
- Spring Web
- Apache Tomcat 10.1 o compatible con Jakarta Servlet
- yt-dlp para obtener el audio de los vídeos
- FFmpeg para convertir el audio a MP3

> La versión de Tomcat debe ser compatible con la versión de Spring Boot y las dependencias utilizadas. El proyecto debe configurarse como WAR para su despliegue externo.

## Funcionamiento

1. El frontend envía la URL de un vídeo de YouTube a la API.
2. El backend valida el formato de la URL.
3. `yt-dlp` descarga y extrae el audio.
4. FFmpeg convierte el audio a MP3 con calidad alta.
5. Se añade la miniatura y los metadatos cuando es posible.
6. La API devuelve el archivo MP3 al cliente.
7. Los archivos temporales se eliminan después de la respuesta.

La conversión tiene un tiempo máximo de ejecución de 3 minutos y se deshabilita la descarga de listas de reproducción.

## Endpoints de la API

### Descargar audio en MP3

**Ruta:** `POST /api/download/mp3`

**Content-Type:** `application/json`

Petición de ejemplo:

```json
{
  "url": "https://www.youtube.com/watch?v=XXXXXXXXXXX"
}
```

Respuesta correcta:
- Código HTTP `200 OK`.
- Contenido binario del archivo MP3.
- Tipo de contenido `audio/mpeg`.
- Cabecera `Content-Disposition` para descargar el archivo con su nombre.

Ejemplo con `curl`:

```bash
curl -X POST "http://localhost:8080/music/api/download/mp3" \
  -H "Content-Type: application/json" \
  -d "{\"url\":\"https://www.youtube.com/watch?v=XXXXXXXXXXX\"}" \
  --output cancion.mp3
```

La URL completa depende del contexto de despliegue asignado por Tomcat. Si el WAR se llama `music-0.0.1-SNAPSHOT.war`, la ruta normalmente será:

`http://localhost:8080/music-0.0.1-SNAPSHOT/api/download/mp3`

Si se configura el contexto como `/music`, la ruta será:

`http://localhost:8080/music/api/download/mp3`

## Configuración

Las propiedades principales se encuentran en `application.properties`:

```properties
spring.application.name=music

api.cancion.mp3=/api/download/mp3

ytdlp.path=C:/ruta/yt-dlp.exe
ffmpeg.location=C:/ruta/ffmpeg/bin
```

### yt-dlp

La propiedad `ytdlp.path` indica la ruta del ejecutable de `yt-dlp`.

### FFmpeg

La propiedad `ffmpeg.location` indica la ubicación de FFmpeg. Debe apuntar a la carpeta donde se encuentran los ejecutables necesarios.

## Despliegue en Apache Tomcat

El proyecto está preparado para desplegarse como aplicación web Java mediante un archivo WAR.

### 1. Configurar el empaquetado

En el `pom.xml`, el proyecto debe utilizar:

```xml
<packaging>war</packaging>
```

La dependencia del servidor Tomcat debe declararse con alcance `provided`, según la configuración compatible con la versión de Spring Boot utilizada.

La clase principal de Spring Boot debe extender `SpringBootServletInitializer` y sobrescribir `configure()` para permitir el despliegue externo.

### 2. Generar el WAR

Ejecuta desde la raíz del proyecto:

```powershell
.\mvnw.cmd clean package
```

El archivo generado estará normalmente en:

```text
target/music-0.0.1-SNAPSHOT.war
```

### 3. Desplegar

Copia el WAR al directorio `webapps` de Tomcat:

```text
apache-tomcat/
└── webapps/
    └── music-0.0.1-SNAPSHOT.war
```

Arranca o reinicia Tomcat y comprueba los logs para verificar que la aplicación se ha desplegado correctamente.

### 4. Probar la API

Con Tomcat ejecutándose en el puerto `8080`, utiliza la ruta correspondiente al nombre del WAR:

```text
http://localhost:8080/music-0.0.1-SNAPSHOT/api/download/mp3
```

El endpoint es de tipo `POST`; no se puede probar correctamente abriendo la URL directamente como una página en el navegador.

- **MusicController:** recibe la petición, devuelve el MP3 y gestiona la limpieza del archivo temporal.
- **MusicService:** define las operaciones del servicio.
- **MusicServiceImp:** valida la URL, ejecuta `yt-dlp`, configura FFmpeg y gestiona los archivos temporales.
