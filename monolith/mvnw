#!/bin/sh
# ----------------------------------------------------------------------------
#  Maven Wrapper
#
#  Descarga Maven la primera vez que se ejecuta y lo guarda en
#  ~/.m2/wrapper/dists. No requiere permisos de administrador ni instalador:
#  solo necesita Java (que ya tienes) y conexion a internet la primera vez.
#
#  Uso:  ./mvnw clean test
# ----------------------------------------------------------------------------
set -e

# La version se lee de .mvn/wrapper/maven-wrapper.properties si existe.
MAVEN_VERSION="3.9.9"
PROPS="$(dirname "$0")/.mvn/wrapper/maven-wrapper.properties"
if [ -f "$PROPS" ]; then
    LEIDA=$(grep -E '^mavenVersion=' "$PROPS" | cut -d'=' -f2 | tr -d '\r\n ')
    [ -n "$LEIDA" ] && MAVEN_VERSION="$LEIDA"
fi

DIST_DIR="$HOME/.m2/wrapper/dists/apache-maven-$MAVEN_VERSION"
MVN_HOME="$DIST_DIR/apache-maven-$MAVEN_VERSION"
MVN_EXEC="$MVN_HOME/bin/mvn"

# --- Comprobar que hay Java ---------------------------------------------------
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
elif command -v java > /dev/null 2>&1; then
    JAVA_CMD="java"
else
    echo "ERROR: no se encontro Java. Instala un JDK 21 o define JAVA_HOME." >&2
    exit 1
fi

# --- Descargar Maven si aun no esta -------------------------------------------
if [ ! -x "$MVN_EXEC" ]; then
    echo "Maven $MAVEN_VERSION no esta en cache. Descargando (solo esta vez)..."
    mkdir -p "$DIST_DIR"
    ZIP="$DIST_DIR/apache-maven-$MAVEN_VERSION-bin.zip"

    # Maven Central va primero: es el origen que usa el wrapper oficial y
    # suele estar permitido en redes corporativas que bloquean otros dominios.
    URL_CENTRAL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"
    URL_CDN="https://dlcdn.apache.org/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip"
    URL_ARCHIVE="https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip"

    descargado=0
    for url in "$URL_CENTRAL" "$URL_CDN" "$URL_ARCHIVE"; do
        echo "  -> $url"
        if command -v curl > /dev/null 2>&1; then
            if curl -fsSL -o "$ZIP" "$url"; then descargado=1; break; fi
        elif command -v wget > /dev/null 2>&1; then
            if wget -q -O "$ZIP" "$url"; then descargado=1; break; fi
        else
            echo "ERROR: se necesita curl o wget para descargar Maven." >&2
            exit 1
        fi
    done

    if [ "$descargado" -ne 1 ]; then
        echo "ERROR: no se pudo descargar Maven." >&2
        echo "Si estas detras de un proxy corporativo, configura la variable" >&2
        echo "https_proxy o descarga el zip a mano en: $DIST_DIR" >&2
        exit 1
    fi

    echo "Extrayendo..."
    # Se usa 'jar' del propio JDK: en Git Bash de Windows no siempre hay unzip.
    JAR_CMD="jar"
    [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/jar" ] && JAR_CMD="$JAVA_HOME/bin/jar"

    ( cd "$DIST_DIR" && \
      if command -v unzip > /dev/null 2>&1; then
          unzip -q "apache-maven-$MAVEN_VERSION-bin.zip"
      else
          "$JAR_CMD" xf "apache-maven-$MAVEN_VERSION-bin.zip"
      fi )

    rm -f "$ZIP"
    chmod +x "$MVN_EXEC" 2>/dev/null || true

    if [ ! -f "$MVN_EXEC" ]; then
        echo "ERROR: la extraccion no produjo $MVN_EXEC" >&2
        exit 1
    fi
    echo "Maven $MAVEN_VERSION listo en $MVN_HOME"
fi

# --- Ejecutar -----------------------------------------------------------------
# Se delega en el propio script mvn de la distribucion: el resolve el
# classpath de arranque, la version de plexus-classworlds y el resto.
export MAVEN_HOME="$MVN_HOME"
export M2_HOME="$MVN_HOME"

exec "$MVN_EXEC" "$@"
