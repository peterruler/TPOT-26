#!/bin/bash
# Install script for TPOT-26 Turing Machine Power
# Installs Maven if not present and builds the project

set -e

echo "Installing TPOT-26 Turing Machine Power..."

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Maven not found. Installing..."
    if command -v apt-get &> /dev/null; then
        sudo apt-get update && sudo apt-get install -y maven
    elif command -v yum &> /dev/null; then
        sudo yum install -y maven
    elif command -v dnf &> /dev/null; then
        sudo dnf install -y maven
    elif command -v pacman &> /dev/null; then
        sudo pacman -S --noconfirm maven
    elif command -v brew &> /dev/null; then
        brew install maven
    else
        echo "Could not install Maven automatically. Please install Maven manually."
        exit 1
    fi
else
    echo "Maven already installed: $(mvn -version | head -1)"
fi

# Build the project
echo "Building project..."
mvn clean package

echo "Installation complete!"
echo "Run with: ./start.sh or mvn exec:java"