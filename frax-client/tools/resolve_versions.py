#!/usr/bin/env python3
"""Resolve exact dependency versions for every FRAX CLIENT target.

Queries the Modrinth and Fabric APIs and writes versions.lock.json next to the
frax-client directory. The lock file is what the Gradle builds and the
modpack builder read, so a build never silently picks a different version.

Run with: python3 frax-client/tools/resolve_versions.py
"""
import json
import pathlib
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
USER_AGENT = "FRAX-CLIENT-build/1.0 (github.com/borsadiyajignesh-sketch/FRAX-CLIENT)"

MC_VERSIONS = [
    "1.20.1", "1.20.4", "1.21.1", "1.21.4", "1.21.5", "1.21.8",
    "1.21.10", "1.21.11", "26.1.2", "26.2", "26.3", "26.4.1",
]

MODS = {
    "fabric-api": "fabric-api",
    "sodium": "sodium",
    "lithium": "lithium",
    "ferrite-core": "ferrite-core",
    "immediatelyfast": "immediatelyfast",
    "modernfix": "modernfix",
    "entityculling": "entityculling",
    "moreculling": "moreculling",
    "dynamic-fps": "dynamic-fps",
    "modmenu": "modmenu",
    "cloth-config": "cloth-config",
}


def get(url: str) -> str:
    last = None
    for attempt in range(4):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
            with urllib.request.urlopen(req, timeout=60) as r:
                return r.read().decode()
        except (urllib.error.URLError, TimeoutError) as e:  # rate limits, hiccups
            last = e
            time.sleep(2 + attempt * 3)
    raise RuntimeError(f"GET {url} failed: {last}")


def get_json(url: str):
    return json.loads(get(url))


def pick_version(versions):
    """Newest release if there is one, otherwise the newest beta/alpha."""
    for channel in ("release", "beta", "alpha"):
        hits = [v for v in versions if v["version_type"] == channel]
        if hits:
            hits.sort(key=lambda v: v["date_published"], reverse=True)
            return hits[0]
    return None


def resolve_mod(slug: str, mc: str):
    query = urllib.parse.urlencode({
        "loaders": json.dumps(["fabric"]),
        "game_versions": json.dumps([mc]),
    })
    chosen = pick_version(get_json(f"https://api.modrinth.com/v2/project/{slug}/version?{query}"))
    if chosen is None:
        return None
    files = chosen["files"]
    primary = next((f for f in files if f.get("primary")), files[0])
    return {
        "version": chosen["version_number"],
        "channel": chosen["version_type"],
        "published": chosen["date_published"][:10],
        "project_id": chosen["project_id"],
        "version_id": chosen["id"],
        "filename": primary["filename"],
        "url": primary["url"],
        "sha1": primary["hashes"]["sha1"],
        "sha512": primary["hashes"]["sha512"],
        "size": primary["size"],
        "requires": sorted(
            d["project_id"] for d in chosen.get("dependencies", [])
            if d.get("dependency_type") == "required" and d.get("project_id")
        ),
    }


def main() -> int:
    lock = {"generated": time.strftime("%Y-%m-%d"), "projects": {}, "minecraft": {}}

    for name, slug in MODS.items():
        p = get_json(f"https://api.modrinth.com/v2/project/{slug}")
        lock["projects"][name] = {
            "id": p["id"],
            "title": p["title"],
            "license": p.get("license", {}).get("id"),
            "client_side": p.get("client_side"),
            "server_side": p.get("server_side"),
            "page": f"https://modrinth.com/mod/{p['slug']}",
        }

    loaders = get_json("https://meta.fabricmc.net/v2/versions/loader")
    lock["fabric_loader"] = next(v["version"] for v in loaders if v["stable"])

    for mc in MC_VERSIONS:
        entry = {}
        for name, slug in MODS.items():
            resolved = resolve_mod(slug, mc)
            if resolved:
                entry[name] = resolved
        lock["minecraft"][mc] = entry
        print(f"{mc}: " + ", ".join(f"{k}={v['version']}" for k, v in entry.items()), flush=True)

    out = ROOT / "versions.lock.json"
    out.write_text(json.dumps(lock, indent=1, sort_keys=True) + "\n")
    print(f"wrote {out}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
