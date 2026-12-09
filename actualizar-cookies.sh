
#!/usr/bin/env bash
set -euo pipefail

PROJECT="/workspaces/MusicRest_API"
SOURCE="$PROJECT/cookies.txt"
DEST="$HOME/.config/yt-dlp/cookies.txt"

if [ ! -s "$SOURCE" ]; then
    echo "ERROR: No existe cookies.txt o está vacío."
    echo "Crea el archivo en la raíz y pega las cookies nuevas."
    exit 1
fi

mkdir -p "$(dirname "$DEST")"
chmod 700 "$(dirname "$DEST")"

mv "$SOURCE" "$DEST"
chmod 600 "$DEST"

echo "Cookies actualizadas correctamente."
echo "Ubicación: $DEST"
