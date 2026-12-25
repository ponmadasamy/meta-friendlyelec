#!/usr/bin/env bash
# =============================================================================
#  meta-friendlyelec — bump VERSION during commit
# =============================================================================
#  Usage:
#    bash bump-version.sh              # show current version
#    bash bump-version.sh patch        # 0.1.0 -> 0.1.1  (fixes)
#    bash bump-version.sh minor        # 0.1.0 -> 0.2.0  (new board/feature)
#    bash bump-version.sh major        # 0.1.0 -> 1.0.0  (breaking)
#    bash bump-version.sh --set 0.2.0
#
#  Bump in the same commit as the layer change. Do not create a git tag
#  unless a release is explicitly requested.
# =============================================================================

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VERSION_FILE="${ROOT}/VERSION"

_die() { echo "ERROR: $*" >&2; exit 1; }

_read_version() {
    [[ -f "${VERSION_FILE}" ]] || _die "VERSION file not found: ${VERSION_FILE}"
    local ver
    ver="$(tr -d '[:space:]' < "${VERSION_FILE}")"
    [[ "${ver}" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || _die "Invalid VERSION '${ver}' (expected MAJOR.MINOR.PATCH)"
    echo "${ver}"
}

_write_version() {
    local ver="$1"
    [[ "${ver}" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || _die "Invalid version '${ver}'"
    printf '%s\n' "${ver}" > "${VERSION_FILE}"
    echo "meta-friendlyelec ${ver}"
}

_bump() {
    local kind="$1" ver major minor patch
    ver="$(_read_version)"
    IFS='.' read -r major minor patch <<< "${ver}"
    case "${kind}" in
        major) major=$((major + 1)); minor=0; patch=0 ;;
        minor) minor=$((minor + 1)); patch=0 ;;
        patch) patch=$((patch + 1)) ;;
        *) _die "Unknown bump '${kind}'" ;;
    esac
    _write_version "${major}.${minor}.${patch}"
}

_usage() {
    cat <<'EOF'
Usage: bash bump-version.sh [patch|minor|major]
       bash bump-version.sh --set <MAJOR.MINOR.PATCH>
       bash bump-version.sh

Bump meta-friendlyelec VERSION in the same commit as the layer change.
Do not create a git tag unless a release is requested.
EOF
}

case "${1:-}" in
    "")
        echo "meta-friendlyelec $(_read_version)"
        ;;
    -h|--help)
        _usage
        ;;
    --set)
        [[ -n "${2:-}" ]] || _die "--set requires MAJOR.MINOR.PATCH"
        _write_version "$2"
        ;;
    patch|minor|major)
        _bump "$1"
        ;;
    *)
        _usage
        exit 1
        ;;
esac
