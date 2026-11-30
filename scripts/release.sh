#!/usr/bin/env bash
# Lokal release: barcha backend image'larini build qiladi va versiya bilan teglaydi.
# Ishlatish: ./scripts/release.sh 2.5.0
# Sandbox/Docker build tarmog'i cheklangan bo'lsa: BUILD_NETWORK=host ./scripts/release.sh 2.5.0
set -euo pipefail

VERSION="${1:-}"
if [[ -z "$VERSION" ]]; then
  echo "Ishlatish: $0 <version>   (masalan: $0 2.5.0)" >&2
  exit 1
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

REGISTRY="${REGISTRY:-ghcr.io/mexasuxa2929}"
PROJECT="${COMPOSE_PROJECT_NAME:-project_market-master}"
BUILD_NETWORK="${BUILD_NETWORK:-}"
SERVICES=(analytics auth delivery discount gateway geo notification order payment product report search shop warehouse)

echo "==> Release $VERSION"
echo "==> Registry: $REGISTRY"

if [[ -n "$BUILD_NETWORK" ]]; then
  echo "==> Build (network=$BUILD_NETWORK)"
  for s in "${SERVICES[@]}"; do
    echo "  - $s"
    docker build --network "$BUILD_NETWORK" \
      -f "$s-service/Dockerfile" \
      -t "$PROJECT-$s-service" .
  done
else
  echo "==> Build (docker compose)"
  docker compose build
fi

echo "==> Tagging"
for s in "${SERVICES[@]}"; do
  docker tag "$PROJECT-$s-service" "$REGISTRY/mexa-$s:$VERSION"
  docker tag "$PROJECT-$s-service" "$REGISTRY/mexa-$s:latest"
  echo "  ✓ $REGISTRY/mexa-$s:$VERSION"
done

if command -v fakeroot >/dev/null 2>&1; then
  echo "==> Desktop .deb"
  ( cd desktop_app && ./gradlew --no-daemon :composeApp:packageDeb )
else
  echo "==> Desktop .deb o'tkazib yuborildi (fakeroot yo'q: sudo apt-get install -y fakeroot)"
fi

cat <<EOF

==> Tayyor. Keyingi qadamlar:
  git add -A
  git commit -m "release: v$VERSION"
  git tag -a v$VERSION -m "Release v$VERSION"
  git push origin master --tags

  # registry'ga push (ixtiyoriy, lokal):
  # docker push $REGISTRY/mexa-<service>:$VERSION
EOF
