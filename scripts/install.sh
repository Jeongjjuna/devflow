#!/bin/bash

set -e

# jar 경로: 인자로 받거나, 이 스크립트와 같은 디렉토리에서 찾음
JAR="${1:-$(dirname "$0")/devflow-all.jar}"

if [ ! -f "$JAR" ]; then
    echo "Error: devflow-all.jar not found."
    echo "Usage: ./install.sh [path/to/devflow-all.jar]"
    exit 1
fi

echo "Installing devflow..."

sudo mkdir -p /usr/local/lib/devflow
sudo cp "$JAR" /usr/local/lib/devflow/devflow.jar

sudo cp "$(dirname "$0")/devflow" /usr/local/bin/devflow
sudo chmod +x /usr/local/bin/devflow

echo "Done! Run: devflow --help"
