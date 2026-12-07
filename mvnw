#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper (Linux / macOS). Descarga la versión de Maven fijada en
# .mvn/wrapper/maven-wrapper.properties (distributionUrl) la primera vez y
# ejecuta Maven con los mismos argumentos.  Uso: ./mvnw clean verify
# ----------------------------------------------------------------------------
set -eu

BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROPS="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"

[ -f "$PROPS" ] || { echo "mvnw: no existe $PROPS" >&2; exit 1; }

DIST_URL=$(sed -n 's/^distributionUrl=//p' "$PROPS" | tr -d '\r' | head -n 1)
[ -n "$DIST_URL" ] || { echo "mvnw: falta distributionUrl en $PROPS" >&2; exit 1; }

DIST_FILE=${DIST_URL##*/}
DIST_NAME=${DIST_FILE%-bin.zip}
DIST_NAME=${DIST_NAME%-bin.tar.gz}
URL_HASH=$(printf '%s' "$DIST_URL" | cksum | cut -d' ' -f1)
MAVEN_HOME_DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$DIST_NAME/$URL_HASH"

if [ ! -x "$MAVEN_HOME_DIR/bin/mvn" ]; then
  echo "mvnw: descargando $DIST_URL" >&2
  TMP_DIR=$(mktemp -d "${TMPDIR:-/tmp}/mvnw.XXXXXX")
  trap 'rm -rf "$TMP_DIR"' EXIT INT TERM

  if command -v curl >/dev/null 2>&1; then
    curl -fsSL -o "$TMP_DIR/$DIST_FILE" "$DIST_URL"
  elif command -v wget >/dev/null 2>&1; then
    wget -q -O "$TMP_DIR/$DIST_FILE" "$DIST_URL"
  else
    echo "mvnw: se necesita curl o wget para descargar Maven" >&2
    exit 1
  fi

  case "$DIST_FILE" in
    *.zip)
      command -v unzip >/dev/null 2>&1 || { echo "mvnw: se necesita unzip" >&2; exit 1; }
      unzip -q "$TMP_DIR/$DIST_FILE" -d "$TMP_DIR/x" ;;
    *.tar.gz)
      mkdir -p "$TMP_DIR/x" && tar -xzf "$TMP_DIR/$DIST_FILE" -C "$TMP_DIR/x" ;;
    *)
      echo "mvnw: formato no soportado: $DIST_FILE" >&2; exit 1 ;;
  esac

  EXTRACTED=$(find "$TMP_DIR/x" -mindepth 1 -maxdepth 1 -type d | head -n 1)
  [ -n "$EXTRACTED" ] || { echo "mvnw: descarga vacía" >&2; exit 1; }
  mkdir -p "$(dirname -- "$MAVEN_HOME_DIR")"
  rm -rf "$MAVEN_HOME_DIR"
  mv "$EXTRACTED" "$MAVEN_HOME_DIR"
  chmod +x "$MAVEN_HOME_DIR/bin/mvn"
fi

export MAVEN_PROJECTBASEDIR="$BASE_DIR"
exec "$MAVEN_HOME_DIR/bin/mvn" "$@"
