#!/bin/sh
# Makes the build image localhost/taskdav-build.
# `podman build` fails on this machine (overlay "invalid argument"), so: run + commit.
# Not Alpine on purpose: the Android SDK's build tools (aapt2, d8) are glibc binaries.
set -e
cd "$(dirname "$0")"
BASE=docker.io/library/eclipse-temurin:17-jdk-noble
podman rm -f taskdav-build-tmp 2>/dev/null || true
nice -n 19 ionice -c3 podman run --name taskdav-build-tmp -v "$PWD":/s:ro,Z "$BASE" sh /s/install-sdk.sh
podman commit -q --change 'ENV ANDROID_HOME=/opt/android-sdk' --change 'WORKDIR /app' \
  taskdav-build-tmp localhost/taskdav-build
podman rm taskdav-build-tmp
