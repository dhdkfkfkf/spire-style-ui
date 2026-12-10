#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

JDK="${JDK_HOME:-/c/Users/10797/.jdks/jdk8u512-b09}"
GAME="${GAME_DIR:-D:/Steam/steamapps/common/SlayTheSpire}"
WORKSHOP="${WORKSHOP_DIR:-D:/Steam/steamapps/workshop/content/646570}"

CP="$GAME/desktop-1.0.jar;$WORKSHOP/1605060445/ModTheSpire.jar;$WORKSHOP/1605833019/BaseMod.jar;$WORKSHOP/1609158507/StSLib.jar"

RUN="build/runs/build-$$-$(date -u +%Y%m%d-%H%M%S)"
rm -rf "$RUN"
mkdir -p "$RUN/classes"

"$JDK/bin/javac" -encoding UTF-8 -source 1.8 -target 1.8 -cp "$CP" \
  -d "$RUN/classes" $(find src/main/java -name '*.java')

cp -r src/main/resources/. "$RUN/classes/"

# Optional: embed a theme for local fat-jar testing. Normal builds stay external.
JAR_NAME="spire-style.jar"
if [ "${EMBED_THEME:-1}" = "1" ]; then
  THEME_DIR="${THEME_DIR:-$PWD/spire-style-theme}"
  if [ ! -f "$THEME_DIR/images/ui/topPanel/bar.png" ]; then
    echo "EmbedTheme: missing $THEME_DIR/images/ui/topPanel/bar.png" >&2
    exit 1
  fi
  mkdir -p "$RUN/classes/spire-style-theme"
  cp -r "$THEME_DIR/." "$RUN/classes/spire-style-theme/"
  (cd "$RUN/classes/spire-style-theme" && find . -type f ! -name 'theme-manifest.txt' \
    | sed 's#^\./##' | sort > theme-manifest.txt)
  JAR_NAME="spire-style.jar"
fi

mkdir -p mod
"$JDK/bin/jar" cf "mod/$JAR_NAME" -C "$RUN/classes" .
echo "built mod/$JAR_NAME"
