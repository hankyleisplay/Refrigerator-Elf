#!/usr/bin/env bash
set -euo pipefail

# Allow ~/.bashrc exports to apply in non-interactive shells
sed -i '/case \$- in/,/esac/d' "$HOME/.bashrc" 2>/dev/null || true

# 1. Install Gradle 9.3.1 (minimum required by AGP 9.1.1) into ~/.local
GRADLE_VERSION="9.3.1"
GRADLE_DIR="$HOME/.local/gradle-${GRADLE_VERSION}"
if [ ! -x "${GRADLE_DIR}/bin/gradle" ]; then
  mkdir -p "$HOME/.local"
  TMP_ZIP="$(mktemp /tmp/gradle-XXXXXX.zip)"
  trap 'rm -f "$TMP_ZIP"' EXIT
  curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$TMP_ZIP"
  unzip -qo "$TMP_ZIP" -d "$HOME/.local"
  rm -f "$TMP_ZIP"
  trap - EXIT
fi

PATH_LINE="export PATH=\"\$HOME/.local/gradle-${GRADLE_VERSION}/bin:\$PATH\""
touch "$HOME/.bashrc"
grep -qxF "$PATH_LINE" "$HOME/.bashrc" || echo "$PATH_LINE" >> "$HOME/.bashrc"
export PATH="${GRADLE_DIR}/bin:$PATH"

# 2. Install required Android SDK packages (compileSdk 36.1, build-tools 36.0.0)
SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"
if command -v sdkmanager >/dev/null 2>&1; then
  MISSING_PKGS=()
  [ -d "${SDK_ROOT}/platforms/android-36.1" ] || MISSING_PKGS+=("platforms;android-36.1")
  [ -d "${SDK_ROOT}/build-tools/36.0.0" ] || MISSING_PKGS+=("build-tools;36.0.0")
  if [ "${#MISSING_PKGS[@]}" -gt 0 ]; then
    (yes || true) | sdkmanager --licenses >/dev/null 2>&1 || true
    sdkmanager "${MISSING_PKGS[@]}"
  fi
fi

# 3. Decode debug keystore required by debugConfig signing in app/build.gradle.kts
if [ -f "debug.keystore.base64" ] && [ ! -f "debug.keystore" ]; then
  base64 -d debug.keystore.base64 > debug.keystore
fi

# 4. Route Maven Central (Gradle + Robolectric) through Google's official mirror
#    to avoid HTTP 429 rate-limiting on repo.maven.apache.org / repo1.maven.org.
mkdir -p "$HOME/.gradle/init.d"
cat <<'EOF' > "$HOME/.gradle/init.d/maven-central-mirror.gradle"
def rewriteRepos = { RepositoryHandler repos ->
    repos.all { ArtifactRepository repo ->
        if (repo instanceof MavenArtifactRepository) {
            def urlStr = repo.url.toString()
            if (urlStr.startsWith("https://repo.maven.apache.org/maven2") ||
                urlStr.startsWith("http://repo.maven.apache.org/maven2") ||
                urlStr.startsWith("https://repo1.maven.org/maven2") ||
                urlStr.startsWith("http://repo1.maven.org/maven2")) {
                repo.url = "https://maven-central.storage-download.googleapis.com/maven2/"
            }
        }
    }
}

gradle.beforeSettings { settings ->
    rewriteRepos(settings.pluginManagement.repositories)
    rewriteRepos(settings.dependencyResolutionManagement.repositories)
}

gradle.allprojects { project ->
    rewriteRepos(project.buildscript.repositories)
    rewriteRepos(project.repositories)
    project.tasks.withType(Test).configureEach { testTask ->
        if (!testTask.systemProperties.containsKey("robolectric.dependency.repo.url")) {
            testTask.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
        }
    }
}
EOF

# Sanity check
gradle --version | head -n 5
