#!/usr/bin/env python3
"""
Convert Velorise: Teyvat Bosses `shared-resources/data` (Minecraft 1.21.1)
into Forge 1.20.1 format (`1.20.1/forge/src/main/resources/data`).

Zero external dependencies (Python 3 standard library only).

What it does:
  1. Renames 1.21 singular directories to 1.20.1 plural (`recipe` -> `recipes`,
     `loot_table` -> `loot_tables`, `advancement` -> `advancements`,
     `structure` -> `structures`, `tags/{item,block,entity_type}` -> plural).
  2. Converts JSON schemas:
       - `recipe/*.json`: `result.id` -> `result.item`
       - `advancement/*.json`: `display.icon.id` -> `display.icon.item`
  3. Maps `c/tags/...` to `forge/tags/...` (1.20.1 Forge convention).
  4. Skips 1.21-only data-driven registries (`enchantment`, `jukebox_song`,
     `minecraft/tags/enchantment`, `*/tags/item/enchantable`) and Fabric-only
     `trinkets/` tags.
  5. Losslessly patches `.nbt` structure palettes to replace 1.21-only Tuff
     variants with 1.20.1 equivalents and downgrades `DataVersion` (3955 -> 3465).
  6. Writes `pack.mcmeta` (`pack_format: 15`) and Forge `biome_modifier`
     (`add_ruin_nautilus_spawns.json`).

Usage (placed in `scripts/convert_data_1201.py`):
  python scripts/convert_data_1201.py
  python scripts/convert_data_1201.py --dry-run
  python scripts/convert_data_1201.py --root . --clean
"""

from __future__ import annotations

import argparse
import gzip
import json
import shutil
import struct
from pathlib import Path
from typing import Any, Tuple

# ---------------------------------------------------------------------------
# Configuration
# ---------------------------------------------------------------------------

MC_1201_DATA_VERSION = 3465
MC_1201_PACK_FORMAT = 15

# Replace 1.21-only Tuff blocks with 1.20.1 equivalents (same blockstate properties).
# `minecraft:tuff` itself exists since 1.17 and is intentionally left untouched.
TUFF_BLOCK_MAP: dict[str, str] = {
    "minecraft:chiseled_tuff": "minecraft:chiseled_deepslate",
    "minecraft:chiseled_tuff_bricks": "minecraft:chiseled_stone_bricks",
    "minecraft:polished_tuff": "minecraft:polished_deepslate",
    "minecraft:polished_tuff_slab": "minecraft:polished_deepslate_slab",
    "minecraft:polished_tuff_stairs": "minecraft:polished_deepslate_stairs",
    "minecraft:tuff_bricks": "minecraft:deepslate_bricks",
    "minecraft:tuff_brick_slab": "minecraft:deepslate_brick_slab",
    "minecraft:tuff_brick_stairs": "minecraft:deepslate_brick_stairs",
    "minecraft:tuff_brick_wall": "minecraft:deepslate_brick_wall",
}

# Relative paths (under `shared-resources/data/`) to skip for 1.20.1.
SKIP_PREFIXES: tuple[str, ...] = (
    "trinkets/",
    "minecraft/tags/enchantment/",
    "minecraft/tags/item/enchantable/",
    "velorise_teyvat_bosses/enchantment/",
    "velorise_teyvat_bosses/jukebox_song/",
    "velorise_teyvat_bosses/tags/item/enchantable/",
)

# Singular -> plural path segment renames.
SEGMENT_RENAMES: dict[str, str] = {
    "recipe": "recipes",
    "loot_table": "loot_tables",
    "advancement": "advancements",
    "structure": "structures",
}

TAG_SUBFOLDER_RENAMES: dict[str, str] = {
    "item": "items",
    "block": "blocks",
    "entity_type": "entity_types",
}

FORGE_BIOME_MODIFIER = {
    "type": "forge:add_spawns",
    "biomes": "#minecraft:is_deep_ocean",
    "spawners": [
        {
            "type": "velorise_teyvat_bosses:ruin_nautilus",
            "weight": 2,
            "minCount": 1,
            "maxCount": 1,
        }
    ],
}

# ---------------------------------------------------------------------------
# Pure-stdlib lossless NBT reader & writer
# ---------------------------------------------------------------------------

TAG_END = 0
TAG_BYTE = 1
TAG_SHORT = 2
TAG_INT = 3
TAG_LONG = 4
TAG_FLOAT = 5
TAG_DOUBLE = 6
TAG_BYTE_ARRAY = 7
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10
TAG_INT_ARRAY = 11
TAG_LONG_ARRAY = 12


class NbtTag:
    """Wrapper preserving exact NBT tag ID (and list element type) for lossless round-trip."""

    __slots__ = ("tag_id", "value", "elem_type")

    def __init__(self, tag_id: int, value: Any, elem_type: int | None = None) -> None:
        self.tag_id = tag_id
        self.value = value
        self.elem_type = elem_type


def _read_str(buf: bytes, pos: int) -> Tuple[str, int]:
    (ln,) = struct.unpack_from(">H", buf, pos)
    pos += 2
    return buf[pos : pos + ln].decode("utf-8"), pos + ln


def _read_payload(buf: bytes, pos: int, tid: int) -> Tuple[NbtTag, int]:
    if tid == TAG_BYTE:
        return NbtTag(tid, struct.unpack_from(">b", buf, pos)[0]), pos + 1
    if tid == TAG_SHORT:
        return NbtTag(tid, struct.unpack_from(">h", buf, pos)[0]), pos + 2
    if tid == TAG_INT:
        return NbtTag(tid, struct.unpack_from(">i", buf, pos)[0]), pos + 4
    if tid == TAG_LONG:
        return NbtTag(tid, struct.unpack_from(">q", buf, pos)[0]), pos + 8
    if tid == TAG_FLOAT:
        return NbtTag(tid, struct.unpack_from(">f", buf, pos)[0]), pos + 4
    if tid == TAG_DOUBLE:
        return NbtTag(tid, struct.unpack_from(">d", buf, pos)[0]), pos + 8
    if tid == TAG_BYTE_ARRAY:
        (ln,) = struct.unpack_from(">i", buf, pos)
        pos += 4
        return NbtTag(tid, buf[pos : pos + ln]), pos + ln
    if tid == TAG_STRING:
        s, pos = _read_str(buf, pos)
        return NbtTag(tid, s), pos
    if tid == TAG_LIST:
        etid = buf[pos]
        pos += 1
        (ln,) = struct.unpack_from(">i", buf, pos)
        pos += 4
        items = []
        for _ in range(ln):
            item, pos = _read_payload(buf, pos, etid)
            items.append(item)
        return NbtTag(tid, items, elem_type=etid), pos
    if tid == TAG_COMPOUND:
        d: dict[str, NbtTag] = {}
        while True:
            ctid = buf[pos]
            pos += 1
            if ctid == TAG_END:
                break
            name, pos = _read_str(buf, pos)
            val, pos = _read_payload(buf, pos, ctid)
            d[name] = val
        return NbtTag(tid, d), pos
    if tid == TAG_INT_ARRAY:
        (ln,) = struct.unpack_from(">i", buf, pos)
        pos += 4
        vals = struct.unpack_from(f">{ln}i", buf, pos)
        return NbtTag(tid, vals), pos + 4 * ln
    if tid == TAG_LONG_ARRAY:
        (ln,) = struct.unpack_from(">i", buf, pos)
        pos += 4
        vals = struct.unpack_from(f">{ln}q", buf, pos)
        return NbtTag(tid, vals), pos + 8 * ln
    raise ValueError(f"Unsupported NBT tag id: {tid}")


def _write_str(out: bytearray, s: str) -> None:
    enc = s.encode("utf-8")
    out.extend(struct.pack(">H", len(enc)))
    out.extend(enc)


def _write_payload(out: bytearray, tag: NbtTag) -> None:
    tid = tag.tag_id
    val = tag.value
    if tid == TAG_BYTE:
        out.extend(struct.pack(">b", val))
    elif tid == TAG_SHORT:
        out.extend(struct.pack(">h", val))
    elif tid == TAG_INT:
        out.extend(struct.pack(">i", val))
    elif tid == TAG_LONG:
        out.extend(struct.pack(">q", val))
    elif tid == TAG_FLOAT:
        out.extend(struct.pack(">f", val))
    elif tid == TAG_DOUBLE:
        out.extend(struct.pack(">d", val))
    elif tid == TAG_BYTE_ARRAY:
        out.extend(struct.pack(">i", len(val)))
        out.extend(val)
    elif tid == TAG_STRING:
        _write_str(out, val)
    elif tid == TAG_LIST:
        etid = tag.elem_type if tag.elem_type is not None else TAG_END
        out.append(etid)
        out.extend(struct.pack(">i", len(val)))
        for item in val:
            _write_payload(out, item)
    elif tid == TAG_COMPOUND:
        for k, v in val.items():
            out.append(v.tag_id)
            _write_str(out, k)
            _write_payload(out, v)
        out.append(TAG_END)
    elif tid == TAG_INT_ARRAY:
        out.extend(struct.pack(">i", len(val)))
        if val:
            out.extend(struct.pack(f">{len(val)}i", *val))
    elif tid == TAG_LONG_ARRAY:
        out.extend(struct.pack(">i", len(val)))
        if val:
            out.extend(struct.pack(f">{len(val)}q", *val))
    else:
        raise ValueError(f"Unsupported NBT tag id: {tid}")


def patch_structure_nbt(src: Path, dst: Path, dry_run: bool) -> dict[str, int]:
    """Patch 1.21-only Tuff blocks inside an NBT structure palette and update DataVersion."""
    with gzip.open(src, "rb") as f:
        raw = f.read()

    root_tid = raw[0]
    root_name, pos = _read_str(raw, 1)
    root_tag, _ = _read_payload(raw, pos, root_tid)

    replacements: dict[str, int] = {}
    if root_tag.tag_id == TAG_COMPOUND:
        dv_tag = root_tag.value.get("DataVersion")
        if dv_tag is not None and dv_tag.tag_id == TAG_INT and dv_tag.value > MC_1201_DATA_VERSION:
            dv_tag.value = MC_1201_DATA_VERSION

        palette_tag = root_tag.value.get("palette")
        if palette_tag is not None and palette_tag.tag_id == TAG_LIST:
            for entry in palette_tag.value:
                if entry.tag_id != TAG_COMPOUND:
                    continue
                name_tag = entry.value.get("Name")
                if name_tag is not None and name_tag.tag_id == TAG_STRING:
                    old_id = name_tag.value
                    new_id = TUFF_BLOCK_MAP.get(old_id)
                    if new_id is not None:
                        name_tag.value = new_id
                        replacements[old_id] = replacements.get(old_id, 0) + 1

    if not dry_run:
        dst.parent.mkdir(parents=True, exist_ok=True)
        out = bytearray()
        out.append(root_tag.tag_id)
        _write_str(out, root_name)
        _write_payload(out, root_tag)
        with gzip.open(dst, "wb", compresslevel=6) as f:
            f.write(bytes(out))

    return replacements


# ---------------------------------------------------------------------------
# Path mapping & JSON schema transforms
# ---------------------------------------------------------------------------


def should_skip(rel_posix: str) -> bool:
    return any(rel_posix.startswith(prefix) for prefix in SKIP_PREFIXES)


def map_rel_path(rel_posix: str, keep_c_tags: bool) -> list[str]:
    parts = rel_posix.split("/")
    if not parts:
        return []

    namespace = parts[0]
    rest = parts[1:]

    # Rename top-level singular data folder (only direct child of namespace).
    if rest and rest[0] in SEGMENT_RENAMES:
        rest[0] = SEGMENT_RENAMES[rest[0]]

    # Rename tags/<singular>/ -> tags/<plural>/
    if len(rest) >= 2 and rest[0] == "tags" and rest[1] in TAG_SUBFOLDER_RENAMES:
        rest[1] = TAG_SUBFOLDER_RENAMES[rest[1]]

    # Map `c` convention namespace -> `forge` on 1.20.1
    if namespace == "c":
        targets = ["/".join(["forge", *rest])]
        if keep_c_tags:
            targets.append("/".join(["c", *rest]))
        return targets

    return ["/".join([namespace, *rest])]


def convert_json(rel_posix: str, data: Any) -> Tuple[Any, bool]:
    """Return (possibly updated data, changed_flag)."""
    changed = False

    # 1.21 recipe: `result.id` -> 1.20.1 `result.item`
    if "/recipe/" in f"/{rel_posix}" and isinstance(data, dict):
        result = data.get("result")
        if isinstance(result, dict) and "id" in result and "item" not in result:
            result = {("item" if k == "id" else k): v for k, v in result.items()}
            data["result"] = result
            changed = True

    # 1.21 advancement: `display.icon.id` -> 1.20.1 `display.icon.item`
    if "/advancement/" in f"/{rel_posix}" and isinstance(data, dict):
        display = data.get("display")
        if isinstance(display, dict):
            icon = display.get("icon")
            if isinstance(icon, dict) and "id" in icon and "item" not in icon:
                icon = {("item" if k == "id" else k): v for k, v in icon.items()}
                display["icon"] = icon
                changed = True

    return data, changed


# ---------------------------------------------------------------------------
# Main runner
# ---------------------------------------------------------------------------


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Convert shared-resources/data (1.21.1) to Forge 1.20.1 format."
    )
    parser.add_argument(
        "--root",
        type=Path,
        default=Path(__file__).resolve().parent.parent,
        help="Repo root containing shared-resources/ and 1.20.1/forge/ (default: parent of script dir).",
    )
    parser.add_argument("--src", type=Path, default=None, help="Override source data/ directory.")
    parser.add_argument("--dst", type=Path, default=None, help="Override destination data/ directory.")
    parser.add_argument("--clean", action="store_true", help="Remove destination data/ before converting.")
    parser.add_argument("--keep-c-tags", action="store_true", help="Also emit c/tags alongside forge/tags.")
    parser.add_argument("--dry-run", action="store_true", help="Report actions without writing files.")
    args = parser.parse_args()

    src_data = args.src or (args.root / "shared-resources" / "data")
    forge_res = args.root / "1.20.1" / "forge" / "src" / "main" / "resources"
    dst_data = args.dst or (forge_res / "data")

    if not src_data.is_dir():
        raise SystemExit(f"Source directory not found: {src_data}")

    if args.clean and dst_data.exists() and not args.dry_run:
        shutil.rmtree(dst_data)

    stats = {
        "copied": 0,
        "json_converted": 0,
        "nbt_total": 0,
        "nbt_patched": 0,
        "skipped": 0,
    }
    patched_nbt_details: dict[str, dict[str, int]] = {}

    for src_file in sorted(src_data.rglob("*")):
        if not src_file.is_file():
            continue
        rel_posix = src_file.relative_to(src_data).as_posix()

        if should_skip(rel_posix):
            stats["skipped"] += 1
            continue

        targets = map_rel_path(rel_posix, args.keep_c_tags)

        for target_rel in targets:
            dst_file = dst_data / target_rel

            if src_file.suffix == ".nbt":
                stats["nbt_total"] += 1
                reps = patch_structure_nbt(src_file, dst_file, args.dry_run)
                if reps:
                    stats["nbt_patched"] += 1
                    patched_nbt_details[target_rel] = reps
            elif src_file.suffix == ".json":
                with src_file.open("r", encoding="utf-8") as f:
                    data = json.load(f)
                data, changed = convert_json(rel_posix, data)
                if changed:
                    stats["json_converted"] += 1
                else:
                    stats["copied"] += 1
                if not args.dry_run:
                    dst_file.parent.mkdir(parents=True, exist_ok=True)
                    with dst_file.open("w", encoding="utf-8", newline="\n") as f:
                        json.dump(data, f, indent=2, ensure_ascii=False)
                        f.write("\n")
            else:
                stats["copied"] += 1
                if not args.dry_run:
                    dst_file.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copy2(src_file, dst_file)

    # Write Forge 1.20.1 biome modifier (replaces NeoForge biome modifier).
    bm_path = dst_data / "velorise_teyvat_bosses" / "forge" / "biome_modifier" / "add_ruin_nautilus_spawns.json"
    if not args.dry_run:
        bm_path.parent.mkdir(parents=True, exist_ok=True)
        with bm_path.open("w", encoding="utf-8", newline="\n") as f:
            json.dump(FORGE_BIOME_MODIFIER, f, indent=2, ensure_ascii=False)
            f.write("\n")

    # Write 1.20.1 pack.mcmeta (pack_format: 15) when using default destination.
    if args.dst is None and not args.dry_run:
        pack_mcmeta = forge_res / "pack.mcmeta"
        pack_mcmeta.parent.mkdir(parents=True, exist_ok=True)
        with pack_mcmeta.open("w", encoding="utf-8", newline="\n") as f:
            json.dump(
                {
                    "pack": {
                        "description": "Velorise: Teyvat Bosses resources & data",
                        "pack_format": MC_1201_PACK_FORMAT,
                    }
                },
                f,
                indent=2,
            )
            f.write("\n")

    mode = "DRY-RUN" if args.dry_run else "DONE"
    print(f"[{mode}] {src_data} -> {dst_data}")
    print(
        f"  JSON converted: {stats['json_converted']} | Copied: {stats['copied']} | "
        f"Skipped (1.21-only/Fabric): {stats['skipped']}"
    )
    print(f"  NBT structures: {stats['nbt_total']} processed, {stats['nbt_patched']} patched")
    for nbt_rel, reps in sorted(patched_nbt_details.items()):
        total_entries = sum(reps.values())
        print(f"    - {nbt_rel}: {total_entries} palette entries ({len(reps)} block types)")
        for old_id, count in sorted(reps.items()):
            print(f"        {old_id} -> {TUFF_BLOCK_MAP[old_id]} (x{count})")


if __name__ == "__main__":
    main()