#!/usr/bin/env python3
"""Download the locked performance mods for one Minecraft version, checked by SHA-512.

Usage: fetch_mods.py <mc-version> <directory>
"""
import hashlib
import json
import pathlib
import sys
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
USER_AGENT = "FRAX-CLIENT-build/1.0 (github.com/borsadiyajignesh-sketch/FRAX-CLIENT)"
SKIP = {"fabric-api"}  # Gradle adds it itself.


def main():
    mc, target = sys.argv[1], pathlib.Path(sys.argv[2])
    mods = json.loads((ROOT / "versions.lock.json").read_text())["minecraft"][mc]
    target.mkdir(parents=True, exist_ok=True)
    for name, mod in sorted(mods.items()):
        if name in SKIP:
            continue
        request = urllib.request.Request(mod["url"], headers={"User-Agent": USER_AGENT})
        with urllib.request.urlopen(request, timeout=120) as response:
            data = response.read()
        if hashlib.sha512(data).hexdigest() != mod["sha512"]:
            raise SystemExit(f"{name}: SHA-512 does not match versions.lock.json")
        (target / mod["filename"]).write_bytes(data)
        print(f"{name} {mod['version']}")


if __name__ == "__main__":
    main()
