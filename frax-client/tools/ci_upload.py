#!/usr/bin/env python3
"""Store CI outputs as git blobs and print their manifest sha as an annotation.

Used by the FRAX workflow so build logs, jars and test screenshots can be
fetched through the GitHub REST API. Blobs are not referenced by any commit,
so they never enter the branch history.

Usage: ci_upload.py <label> <file-or-dir>...
"""
import base64
import gzip
import json
import os
import pathlib
import sys
import urllib.request

MAX_BYTES = 30 * 1024 * 1024


def create_blob(repo: str, token: str, data: bytes) -> str:
    body = json.dumps({"content": base64.b64encode(data).decode(), "encoding": "base64"}).encode()
    req = urllib.request.Request(
        f"https://api.github.com/repos/{repo}/git/blobs",
        data=body,
        headers={"Authorization": f"Bearer {token}", "Accept": "application/vnd.github+json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)["sha"]


def main() -> int:
    label, roots = sys.argv[1], sys.argv[2:]
    repo, token = os.environ["GITHUB_REPOSITORY"], os.environ["GH_TOKEN"]
    manifest = {}
    for root in map(pathlib.Path, roots):
        if not root.exists():
            continue
        files = [root] if root.is_file() else sorted(p for p in root.rglob("*") if p.is_file())
        for f in files:
            rel = f.name if root.is_file() else str(f.relative_to(root))
            data = f.read_bytes()
            if f.suffix in (".log", ".txt") and len(data) > 200_000:
                data, rel = gzip.compress(data), rel + ".gz"
            if len(data) > MAX_BYTES:
                print(f"skipping {rel}: {len(data)} bytes", file=sys.stderr)
                continue
            manifest[rel] = create_blob(repo, token, data)
    sha = create_blob(repo, token, json.dumps(manifest, indent=1).encode())
    print(f"::notice title=frax-manifest::{label} {sha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
