#!/usr/bin/env python3
"""Renders the FRAX mark (gui/Logo.java) as the mod icon. Standard library only."""
import pathlib
import re
import struct
import zlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOGO = ROOT / "common/src/main/java/com/jigneshgaming/frax/gui/Logo.java"
ICON = ROOT / "adapters/all/resources/assets/frax/icon.png"
SCALE = 8
BLACK = (0, 0, 0, 255)
WHITE = (255, 255, 255, 255)


def mark():
    body = LOGO.read_text().split("MARK = {", 1)[1].split("};", 1)[0]
    rows = re.findall(r'"([.#]+)"', body)
    if len(rows) != 16 or any(len(r) != 16 for r in rows):
        raise SystemExit("Logo.MARK is not 16x16")
    return rows


def png(width, height, pixels):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    raw = b"".join(b"\x00" + bytes(v for p in pixels[y * width:(y + 1) * width] for v in p) for y in range(height))
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def main():
    rows = mark()
    size = 16 * SCALE
    pixels = [WHITE if rows[y // SCALE][x // SCALE] == "#" else BLACK for y in range(size) for x in range(size)]
    ICON.parent.mkdir(parents=True, exist_ok=True)
    ICON.write_bytes(png(size, size, pixels))
    print(f"wrote {ICON.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
