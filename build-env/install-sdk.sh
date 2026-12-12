#!/bin/sh
# Runs inside the base image (see make-image.sh): installs the Android SDK.
set -e
export ANDROID_HOME=/opt/android-sdk
CMDLINE_TOOLS=commandlinetools-linux-13114758_latest.zip
apt-get update && apt-get install -y --no-install-recommends unzip curl
rm -rf /var/lib/apt/lists/*
mkdir -p $ANDROID_HOME/cmdline-tools
curl -fsSL -o /root/ct.zip https://dl.google.com/android/repository/$CMDLINE_TOOLS
unzip -q /root/ct.zip -d $ANDROID_HOME/cmdline-tools
mv $ANDROID_HOME/cmdline-tools/cmdline-tools $ANDROID_HOME/cmdline-tools/latest
rm /root/ct.zip
yes | $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --licenses > /dev/null
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --install \
  "platforms;android-35" "build-tools;35.0.0" "platform-tools" > /dev/null
chmod -R a+rwX $ANDROID_HOME
