#!/bin/bash
# Install script for TPOT-26 Turing Machine Power (macOS)
# Installs Maven via Homebrew if not present and builds the project

set -e

echo "Installing TPOT-26 Turing Machine Power..."

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Maven not found. Installing via Homebrew..."
    if command -v brew &> /dev/null; then
        brew install maven
    else
        echo "Homebrew not found. Please install Homebrew first: https://brew.sh"
        exit 1
    fi
else
    echo "Maven already installed: $(mvn -version | head -1)"
fi

# Build the project
echo "Building project..."
mvn clean package

echo "Installation complete!"
echo "Run with: ./start_mac.sh or mvn exec:java"