#!/usr/bin/env bash
set -euo pipefail

script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
repo_root="$(cd -- "$script_dir/.." && pwd)"
api_dir="${API_PHP_DIR:-$repo_root/../API_PHP}"
api_port="${API_PORT:-8000}"

if [[ ! -f "$api_dir/koneks.php" ]]; then
    echo "API PHP tidak ditemukan di: $api_dir" >&2
    echo "Atur API_PHP_DIR ke folder yang berisi koneks.php." >&2
    exit 1
fi

echo "Menyajikan API PHP di http://0.0.0.0:$api_port/"
exec php -S "0.0.0.0:$api_port" -t "$api_dir"
