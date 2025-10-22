#!/bin/bash

# Path to your .env file
ENV_FILE="./.env"

# Make sure .env exists
if [[ ! -f "$ENV_FILE" ]]; then
    echo "Error: $ENV_FILE not found!"
    exit 1
fi

# Read full line from version.txt
VERSION_LINE=$(cat version.txt)

# Print for logging
echo "Updating: $VERSION_LINE"

# Extract the variable name (everything before =)
VAR_NAME=$(echo "$VERSION_LINE" | cut -d '=' -f1)

# Detect OS and update accordingly
if [[ "$OSTYPE" == "darwin"* ]]; then
    # macOS requires empty string after -i
    if grep -q "^$VAR_NAME=" "$ENV_FILE"; then
        sed -i '' "s|^$VAR_NAME=.*|$VERSION_LINE|" "$ENV_FILE"
    else
        echo "$VERSION_LINE" >> "$ENV_FILE"
    fi
else
    # Linux
    if grep -q "^$VAR_NAME=" "$ENV_FILE"; then
        sed -i "s|^$VAR_NAME=.*|$VERSION_LINE|" "$ENV_FILE"
    else
        echo "$VERSION_LINE" >> "$ENV_FILE"
    fi
fi

echo "✓ Successfully updated $VAR_NAME in $ENV_FILE"