#!/bin/bash

set -e

echo "Installing devflow..."

sudo mkdir -p /usr/local/lib/devflow
sudo cp build/libs/devflow-all.jar /usr/local/lib/devflow/devflow.jar

sudo cp scripts/devflow /usr/local/bin/devflow
sudo chmod +x /usr/local/bin/devflow

echo "Installed!"
echo "Run: devflow jira-sync feature/PAY-123"
