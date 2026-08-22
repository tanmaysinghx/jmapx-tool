#!/usr/bin/env bash
set -euo pipefail

echo "=================================================="
echo " Building JMapX Custom JDK 25 Lightweight Runtime "
echo "=================================================="

OUTPUT_DIR="${1:-target/jmapx-jre}"
JAVA_HOME="${JAVA_HOME:-$(dirname $(dirname $(which java)))}"

echo "Using Java base at: ${JAVA_HOME}"
echo "Output directory:   ${OUTPUT_DIR}"

rm -rf "${OUTPUT_DIR}"

"${JAVA_HOME}/bin/jlink" \
  --add-modules java.base,java.logging,java.desktop,java.net.http,java.management,java.naming,java.sql,jdk.unsupported \
  --strip-debug \
  --no-man-pages \
  --no-header-files \
  --compress=zip-9 \
  --output "${OUTPUT_DIR}"

echo "=================================================="
echo " JRE created successfully! Size:"
du -sh "${OUTPUT_DIR}"
echo "=================================================="
