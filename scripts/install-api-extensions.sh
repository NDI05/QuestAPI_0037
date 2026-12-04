#!/usr/bin/env bash
set -euo pipefail
script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
repo_root="$(cd -- "$script_dir/.." && pwd)"
api_dir="${API_PHP_DIR:-$repo_root/../API_PHP}"
if [[ ! -f "$api_dir/koneks.php" ]]; then
    echo "Folder API PHP tidak ditemukan: $api_dir" >&2
    exit 1
fi
for name in baca1Teman.php editTM.php deleteTM.php; do
    if [[ -e "$api_dir/$name" ]] && ! cmp -s "$repo_root/api/$name" "$api_dir/$name"; then
        echo "File berbeda sudah ada, tidak ditimpa: $api_dir/$name" >&2
        exit 1
    fi
done
for name in baca1Teman.php editTM.php deleteTM.php; do
    cp "$repo_root/api/$name" "$api_dir/$name"
done
echo "Endpoint Detail, Edit, dan Hapus tersedia di $api_dir"
