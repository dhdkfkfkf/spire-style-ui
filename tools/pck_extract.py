#!/usr/bin/env python3
"""Read a Godot .pck as data and extract its files safely.

The pack is untrusted input: paths are sanitized, traversal is rejected, and
nothing is executed. Run with `python -I tools/pck_extract.py <pack> <outdir>`.

Supports Godot 4 PCK v2 (no pack_flags) and v3 (with pack_flags).
"""
from __future__ import annotations

import hashlib
import os
import struct
import sys
from collections import Counter

MAGIC = 0x43504447  # "GDPC"


class Reader:
    def __init__(self, data: bytes):
        self.data = data
        self.pos = 0

    def u32(self) -> int:
        (v,) = struct.unpack_from("<I", self.data, self.pos)
        self.pos += 4
        return v

    def u64(self) -> int:
        (v,) = struct.unpack_from("<Q", self.data, self.pos)
        self.pos += 8
        return v

    def raw(self, n: int) -> bytes:
        b = self.data[self.pos:self.pos + n]
        if len(b) != n:
            raise ValueError("truncated pack")
        self.pos += n
        return b


def parse_header(r: Reader):
    magic = r.u32()
    if magic != MAGIC:
        raise ValueError(f"not a Godot pck (magic={magic:#x})")
    version = r.u32()
    major = r.u32()
    minor = r.u32()
    patch = r.u32()
    flags = r.u32() if version >= 3 else 0
    file_base = r.u64()
    if version >= 3:
        # Godot 4.4+: the file index lives at the end of the pack.
        dir_offset = r.u64()
        count_pos = dir_offset + 4
        count = struct.unpack_from("<I", r.data, dir_offset)[0]
    else:
        r.raw(16 * 4)  # reserved
        dir_offset = r.pos
        count_pos = dir_offset
        count = r.u32()
    return {
        "version": version,
        "engine": f"{major}.{minor}.{patch}",
        "flags": flags,
        "file_base": file_base,
        "dir_offset": dir_offset,
        "count": count,
        "count_pos": count_pos,
    }


def parse_entries(data: bytes, header):
    r = Reader(data)
    r.pos = header["count_pos"]
    version = header["version"]
    entries = []
    for _ in range(header["count"]):
        n = r.u32()
        if n <= 0 or n > 4096:
            raise ValueError(f"bad path length {n}")
        path = r.raw(n).decode("utf-8", "replace").rstrip("\x00")
        offset = r.u64()
        size = r.u64()
        md5 = r.raw(16) if version >= 2 else b""
        flags = r.u32() if version >= 2 else 0
        entries.append({
            "path": path,
            "offset": offset,
            "size": size,
            "md5": md5.hex(),
            "flags": flags,
        })
    return entries


def safe_rel(path: str) -> str | None:
    p = path.replace("\\", "/").lstrip("/")
    parts = [x for x in p.split("/") if x not in ("", ".")]
    if not parts or any(x == ".." for x in parts):
        return None
    # Reject Windows device names and reserved characters.
    cleaned = []
    for part in parts:
        if part.split(".")[0].upper() in {"CON", "PRN", "AUX", "NUL"}:
            return None
        cleaned.append("".join(c if c.isprintable() and c not in '<>:"|?*' else "_" for c in part))
    return os.path.join(*cleaned)


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    pack_path, out_dir = sys.argv[1], sys.argv[2]
    with open(pack_path, "rb") as fh:
        data = fh.read()

    header = parse_header(Reader(data))
    entries = parse_entries(data, header)
    print(f"pack v{header['version']} engine={header['engine']} files={header['count']} "
          f"file_base={header['file_base']} flags={header['flags']}")

    os.makedirs(out_dir, exist_ok=True)
    total = 0
    written = 0
    skipped = []
    for e in entries:
        rel = safe_rel(e["path"])
        if rel is None:
            skipped.append(e["path"])
            continue
        start = header["file_base"] + e["offset"]
        blob = data[start:start + e["size"]]
        if len(blob) != e["size"]:
            print("TRUNCATED", e["path"], e["size"], "got", len(blob))
            continue
        dst = os.path.join(out_dir, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(dst, "wb") as out:
            out.write(blob)
        total += len(blob)
        written += 1

    print(f"extracted {written} files, {total/1024/1024:.1f} MiB -> {out_dir}")
    if skipped:
        print("skipped unsafe paths:", skipped[:10])

    exts = Counter(os.path.splitext(e["path"])[1].lower() for e in entries)
    print("by extension:")
    for ext, n in exts.most_common():
        print(f"  {ext or '(none)'}: {n}")

    tops = Counter(e["path"].lstrip("/").split("/")[0] for e in entries)
    print("top-level:")
    for name, n in tops.most_common(20):
        print(f"  {name}: {n}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
