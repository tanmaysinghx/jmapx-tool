#!/usr/bin/env bash
set -euo pipefail

echo "=================================================="
echo " Packaging JMapX Local Release Archives (v0.1.0) "
echo "=================================================="

ROOT_DIR="$(cd "$(dirname "$0")/../.." && pwd)"
RELEASE_DIR="${ROOT_DIR}/distribution/release/output"

rm -rf "${RELEASE_DIR}"
mkdir -p "${RELEASE_DIR}"

# 1. Build Web UI
echo "[1/4] Building jmapx-ui web bundle..."
cd "${ROOT_DIR}/jmapx-ui"
npm ci
npm run build
mkdir -p "${ROOT_DIR}/jmapx-server/src/main/resources/web"
cp -r dist/* "${ROOT_DIR}/jmapx-server/src/main/resources/web/"

# 2. Build Java classes
echo "[2/4] Compiling Java modules..."
cd "${ROOT_DIR}"
JACKSON_CP="$(find ~/.m2/repository/com/fasterxml/jackson/core -name "*.jar" | tr '\n' ':')"
ASM_CP="$(find ~/.m2/repository/org/ow2/asm -name "*.jar" | tr '\n' ':')"
PICO_CP="$(find ~/.m2/repository/info/picocli -name "*.jar" | tr '\n' ':')"

mkdir -p jmapx-api/target/classes jmapx-bytecode/target/classes jmapx-core/target/classes jmapx-server/target/classes jmapx-cli/target/classes

javac --release 25 -d jmapx-api/target/classes $(find jmapx-api/src/main/java -name "*.java")
javac --release 25 -cp "jmapx-api/target/classes:$ASM_CP" -d jmapx-bytecode/target/classes $(find jmapx-bytecode/src/main/java -name "*.java")
javac --release 25 -cp "jmapx-api/target/classes:jmapx-bytecode/target/classes:$ASM_CP:$JACKSON_CP" -d jmapx-core/target/classes $(find jmapx-core/src/main/java -name "*.java")
javac --release 25 -cp "jmapx-api/target/classes:jmapx-core/target/classes:jmapx-bytecode/target/classes:$ASM_CP:$JACKSON_CP" -d jmapx-server/target/classes $(find jmapx-server/src/main/java -name "*.java")
cp -r jmapx-server/src/main/resources/web jmapx-server/target/classes/
javac --release 25 -cp "jmapx-api/target/classes:jmapx-core/target/classes:jmapx-server/target/classes:jmapx-bytecode/target/classes:$PICO_CP:$JACKSON_CP" -d jmapx-cli/target/classes $(find jmapx-cli/src/main/java -name "*.java")

# 3. Create standalone executable JAR
echo "[3/4] Creating standalone executable JAR..."
STANDALONE_JAR="${RELEASE_DIR}/jmapx-standalone.jar"
mkdir -p target/fat-jar
cp -r jmapx-api/target/classes/* target/fat-jar/
cp -r jmapx-bytecode/target/classes/* target/fat-jar/
cp -r jmapx-core/target/classes/* target/fat-jar/
cp -r jmapx-server/target/classes/* target/fat-jar/
cp -r jmapx-cli/target/classes/* target/fat-jar/

# Extract third-party dependency jars into fat-jar
cd target/fat-jar
for jar in $(find ~/.m2/repository/com/fasterxml/jackson/core ~/.m2/repository/org/ow2/asm ~/.m2/repository/info/picocli -name "*.jar" 2>/dev/null); do
  jar xf "$jar" 2>/dev/null || true
done
rm -rf META-INF/*.SF META-INF/*.DSA META-INF/*.RSA

cat << 'EOF' > META-INF/MANIFEST.MF
Manifest-Version: 1.0
Main-Class: io.jmapx.cli.JMapXCli

EOF

jar cmf META-INF/MANIFEST.MF "${STANDALONE_JAR}" .
cd "${ROOT_DIR}"
rm -rf target/fat-jar

# 4. Build custom JRE and create tarball package
echo "[4/4] Creating jlink custom JRE tarball..."
chmod +x distribution/jlink/build-jre.sh
./distribution/jlink/build-jre.sh target/release-jre

PACKAGE_STAGING="${RELEASE_DIR}/jmapx-v0.1.0"
mkdir -p "${PACKAGE_STAGING}/bin"
cp -r target/release-jre "${PACKAGE_STAGING}/jre"
cp "${STANDALONE_JAR}" "${PACKAGE_STAGING}/bin/jmapx-standalone.jar"

cat << 'EOF' > "${PACKAGE_STAGING}/bin/jmapx"
#!/usr/bin/env bash
DIR="$(cd "$(dirname "$0")/.." && pwd)"
exec "${DIR}/jre/bin/java" -jar "${DIR}/bin/jmapx-standalone.jar" "$@"
EOF
chmod +x "${PACKAGE_STAGING}/bin/jmapx"

cd "${RELEASE_DIR}"
tar -czvf "jmapx-v0.1.0-macos-arm64.tar.gz" jmapx-v0.1.0
rm -rf jmapx-v0.1.0

echo "=================================================="
echo " Local Release Archives Created Successfully!"
echo " Output Location: ${RELEASE_DIR}"
ls -lh "${RELEASE_DIR}"
echo "=================================================="
