#!/usr/bin/env bash
# Publishes the current version from any computer signed in to GitHub (gh auth login): GitHub builds the APK, signs
# it with the key kept in the repo's secrets, and publishes it; installed copies of My Tv then offer it as an update.
# Usage: bump versionCode and versionName in app/build.gradle.kts, commit and push, then ./release.sh "notes"
set -euo pipefail
cd "$(dirname "$0")"
NOTES="${1:?usage: ./release.sh \"notes shown in the app\"}"
REPO=$(sed -n 's/^const val RELEASES_REPO = "\(.*\)"$/\1/p' app/src/main/kotlin/com/shoqremote/app/Updater.kt)
CODE=$(sed -n 's/.*versionCode = \([0-9]*\).*/\1/p' app/build.gradle.kts)
if gh release view "v$CODE" --repo "$REPO" >/dev/null 2>&1; then
    echo "v$CODE is already published. Bump versionCode and versionName in app/build.gradle.kts first."
    exit 1
fi
git fetch -q origin main
if [ "$(git rev-parse HEAD)" != "$(git rev-parse origin/main)" ]; then
    echo "Commit and push your changes to main first: GitHub builds what is on main."
    exit 1
fi
gh workflow run release.yml --repo "$REPO" --ref main -f notes="$NOTES"
sleep 5
RUN=$(gh run list --repo "$REPO" --workflow release.yml --limit 1 --json databaseId -q '.[0].databaseId')
gh run watch "$RUN" --repo "$REPO" --exit-status
echo "Published: https://github.com/$REPO/releases/tag/v$CODE"
