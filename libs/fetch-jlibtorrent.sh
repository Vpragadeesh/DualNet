#!/usr/bin/env bash
# Populate the local Maven mirror for jlibtorrent (native libtorrent bindings).
#
# The canonical repository is https://dl.frostwire.com/maven, but some networks
# block that host (TLS-inspecting proxies return an HTML block page, which Gradle
# reports as an unresolved dependency). The identical AAR is attached to the
# upstream GitHub release, and GitHub is reachable on those networks, so this
# script mirrors it locally. The mirror lives in libs/m2/ and is git-ignored.
#
# Usage: ./libs/fetch-jlibtorrent.sh [version]
set -euo pipefail

VERSION="${1:-2.1.3.3}"
GROUP_PATH="com/frostwire/jlibtorrent-android/${VERSION}"
DEST_DIR="$(cd "$(dirname "$0")" && pwd)/m2/${GROUP_PATH}"
BASE="https://github.com/frostwire/frostwire-jlibtorrent/releases/download/release/${VERSION}"
AAR="jlibtorrent-android-${VERSION}.aar"

mkdir -p "${DEST_DIR}"

if [ -f "${DEST_DIR}/${AAR}" ] && head -c 2 "${DEST_DIR}/${AAR}" | grep -qv '<'; then
  echo "already present: ${DEST_DIR}/${AAR}"
else
  echo "downloading ${AAR} (about 63 MB, all ABIs)..."
  curl -fsSL --retry 3 -o "${DEST_DIR}/${AAR}" "${BASE}/${AAR}"
  # A blocked host returns an HTML page instead of the archive; fail loudly.
  if ! unzip -tqq "${DEST_DIR}/${AAR}" >/dev/null 2>&1; then
    echo "error: downloaded file is not a valid AAR (blocked by a proxy?)" >&2
    rm -f "${DEST_DIR}/${AAR}"
    exit 1
  fi
fi

cat > "${DEST_DIR}/jlibtorrent-android-${VERSION}.pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.frostwire</groupId>
  <artifactId>jlibtorrent-android</artifactId>
  <version>${VERSION}</version>
  <packaging>aar</packaging>
  <name>jlibtorrent-android</name>
  <description>libtorrent bindings for Android (local mirror of the GitHub release AAR)</description>
</project>
POM

echo "mirrored into ${DEST_DIR}"
