#!/bin/sh
# Build the APK in a one-shot container, at the lowest CPU/IO priority.
#   build-env/build.sh                 -> debug APK
#   build-env/build.sh assembleRelease -PuseDebugKeystore
# The Gradle cache lives in .gradle-home/, the signing key in .android-home/ (both gitignored;
# keep the key: the phone accepts updates only with the same key).
set -e
cd "$(dirname "$0")/.."
podman image exists localhost/taskdav-build || build-env/make-image.sh
mkdir -p .gradle-home
exec nice -n 19 ionice -c3 podman run --rm \
  -v "$PWD":/app:Z -e GRADLE_USER_HOME=/app/.gradle-home -e ANDROID_USER_HOME=/app/.android-home \
  localhost/taskdav-build ./gradlew --no-daemon ${@:-assembleDebug}
