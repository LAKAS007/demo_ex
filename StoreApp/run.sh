#!/usr/bin/env bash
set -e
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
cd "$(dirname "$0")"
gradle run --no-daemon
