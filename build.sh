#!/bin/bash
set -e  # Exit on any error

# Read current version
VERSION=$(cat version.txt)
#!/bin/bash

# Split version and bump patch number
IFS='.' read -r major minor patch <<< "$VERSION"
patch=$((patch + 1))
NEW_VERSION="$major.$minor.$patch"

# Update version.txt
echo "$NEW_VERSION" > version.txt

# Build and tag image
docker build -t sokny/talk-app:$NEW_VERSION .

# (Optional) Push to registry
docker push sokny/talk-app:$NEW_VERSION

echo "✅ Built and tagged: sokny/talk-app:$NEW_VERSION"
