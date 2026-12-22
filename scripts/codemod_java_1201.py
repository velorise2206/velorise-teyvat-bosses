#!/usr/bin/env python3
"""
Step 2 Codemod: Copy `1.21.1/common/src/main/java` into `1.20.1/forge/src/main/java`
and automatically transform high-volume Minecraft 1.21.1 -> Forge 1.20.1 Java APIs.

Zero external dependencies (Python 3 standard library only).

What it automates:
  1. VertexConsumer chains (~1,600+ calls across 38 files):
       - .addVertex(pose, ...)   -> .vertex(pose.pose(), ...)
       - .addVertex(mat, ...)    -> .vertex(mat, ...)
       - .setColor(...)          -> .color(...)
       - .setUv(...)             -> .uv(...)
       - .setOverlay(...)        -> .overlayCoords(...)
       - .setLight(...)          -> .uv2(...)
       - .setNormal(pose, x,y,z) -> .normal(pose.normal(), x,y,z)
       - .setNormal(x, y, z)     -> .normal(x, y, z)
       - Appends `.endVertex()` before the statement-terminating `;`
  2. EntityModel.renderToBuffer & ModelPart.render (~23 models + ~75 callers):
       - Overrides: `(..., int color)` -> `(..., float red, float green, float blue, float alpha)`
       - Callers: unpacks 0xAARRGGBB hex literals or int expressions into `(r, g, b, a)` floats
       - 4-arg `renderToBuffer(ps, vc, light, ov)` -> appends `, 1.0F, 1.0F, 1.0F, 1.0F`
  3. SoundEvents, Particles & 1.21-only Vanilla Items:
       - Strips `.value()` from `GENERIC_EXPLODE`, `TRIDENT_*` (keeps `UI_BUTTON_CLICK.value()`)
       - Maps `SoundEvents.BREEZE_*` -> 1.20.1 vanilla sound equivalents
       - Maps `ParticleTypes.GUST_EMITTER_SMALL/LARGE` -> `CLOUD` / `EXPLOSION`
       - Maps `Items.BREEZE_ROD` / `Items.WIND_CHARGE` -> `PHANTOM_MEMBRANE` / `FEATHER`
  4. ResourceLocation 1.21 factories -> `new ResourceLocation(...)`
  5. Item.appendHoverText (`TooltipContext` -> `@Nullable Level`)
  6. Prints a checklist of remaining manual-port files (DataComponents, Networking,
     CustomRecipes, ArmorMaterial, Enchantments, STEP_HEIGHT, FlatArenaStructure, JEI).

Usage (placed in `scripts/codemod_java_1201.py`):
  python scripts/codemod_java_1201.py --copy
  python scripts/codemod_java_1201.py --dry-run
"""

from __future__ import annotations

import argparse
import re
import shutil
from pathlib import Path
from typing import Tuple

# ---------------------------------------------------------------------------
# Replacement maps
# ---------------------------------------------------------------------------

# SoundEvents that became Holder.Reference in 1.20.5/1.21 (raw SoundEvent in 1.20.1).
# NOTE: SoundEvents.UI_BUTTON_CLICK IS a Holder.Reference in 1.20.1 -> keep `.value()`!
STRIP_SOUND_VALUE: tuple[str, ...] = (
    "GENERIC_EXPLODE",
    "TRIDENT_RIPTIDE_2",
    "TRIDENT_RIPTIDE_3",
    "TRIDENT_THROW",
    "TRIDENT_THUNDER",
)

BREEZE_SOUND_MAP: dict[str, str] = {
    "SoundEvents.BREEZE_WIND_CHARGE_BURST.value()": "SoundEvents.GENERIC_EXPLODE",
    "SoundEvents.BREEZE_WIND_CHARGE_BURST": "SoundEvents.GENERIC_EXPLODE",
    "SoundEvents.BREEZE_SHOOT": "SoundEvents.PLAYER_ATTACK_SWEEP",
    "SoundEvents.BREEZE_WHIRL": "SoundEvents.ELYTRA_FLYING",
    "SoundEvents.BREEZE_INHALE": "SoundEvents.PHANTOM_FLAP",
    "SoundEvents.BREEZE_JUMP": "SoundEvents.ENDER_DRAGON_FLAP",
    "SoundEvents.BREEZE_IDLE_AIR": "SoundEvents.ELYTRA_FLYING",
    "SoundEvents.BREEZE_DEATH": "SoundEvents.PHANTOM_DEATH",
}

PARTICLE_121_MAP: dict[str, str] = {
    "ParticleTypes.GUST_EMITTER_SMALL": "ParticleTypes.CLOUD",
    "ParticleTypes.GUST_EMITTER_LARGE": "ParticleTypes.EXPLOSION",
}

ITEM_121_MAP: dict[str, str] = {
    "Items.BREEZE_ROD": "Items.PHANTOM_MEMBRANE",
    "Items.WIND_CHARGE": "Items.FEATHER",
}

# ---------------------------------------------------------------------------
# Balanced-parenthesis helper
# ---------------------------------------------------------------------------


def find_matching_paren(text: str, open_idx: int) -> int:
    """Given index of '(', return index of matching ')' respecting strings/chars."""
    depth = 0
    i = open_idx
    n = len(text)
    in_str = False
    in_chr = False
    while i < n:
        ch = text[i]
        if in_str:
            if ch == "\\":
                i += 2
                continue
            if ch == '"':
                in_str = False
        elif in_chr:
            if ch == "\\":
                i += 2
                continue
            if ch == "'":
                in_chr = False
        else:
            if ch == '"':
                in_str = True
            elif ch == "'":
                in_chr = True
            elif ch == "(":
                depth += 1
            elif ch == ")":
                depth -= 1
                if depth == 0:
                    return i
        i += 1
    return -1


def split_top_level_args(arg_str: str) -> list[str]:
    """Split comma-separated Java arguments at parenthesis depth 0."""
    args: list[str] = []
    cur: list[str] = []
    depth = 0
    in_str = False
    in_chr = False
    i = 0
    while i < len(arg_str):
        ch = arg_str[i]
        if in_str:
            cur.append(ch)
            if ch == "\\" and i + 1 < len(arg_str):
                i += 1
                cur.append(arg_str[i])
            elif ch == '"':
                in_str = False
        elif in_chr:
            cur.append(ch)
            if ch == "\\" and i + 1 < len(arg_str):
                i += 1
                cur.append(arg_str[i])
            elif ch == "'":
                in_chr = False
        else:
            if ch == '"':
                in_str = True
                cur.append(ch)
            elif ch == "'":
                in_chr = True
                cur.append(ch)
            elif ch in "([{":
                depth += 1
                cur.append(ch)
            elif ch in ")]}":
                depth -= 1
                cur.append(ch)
            elif ch == "," and depth == 0:
                args.append("".join(cur).strip())
                cur = []
            else:
                cur.append(ch)
        i += 1
    tail = "".join(cur).strip()
    if tail:
        args.append(tail)
    return args


def find_statement_semicolon(text: str, start_idx: int) -> int:
    """Find the `;` ending a Java statement starting at `start_idx` (outside parens/strings)."""
    depth = 0
    in_str = False
    in_chr = False
    i = start_idx
    n = len(text)
    while i < n:
        ch = text[i]
        if in_str:
            if ch == "\\":
                i += 2
                continue
            if ch == '"':
                in_str = False
        elif in_chr:
            if ch == "\\":
                i += 2
                continue
            if ch == "'":
                in_chr = False
        else:
            if ch == '"':
                in_str = True
            elif ch == "'":
                in_chr = True
            elif ch in "([{":
                depth += 1
            elif ch in ")]}":
                depth -= 1
            elif ch == ";" and depth == 0:
                return i
        i += 1
    return -1


# ---------------------------------------------------------------------------
# Transform 1: VertexConsumer 1.21 -> 1.20.1
# ---------------------------------------------------------------------------

VC_METHOD_MAP = {
    ".addVertex(": ".vertex(",
    ".setColor(": ".color(",
    ".setUv(": ".uv(",
    ".setOverlay(": ".overlayCoords(",
    ".setLight(": ".uv2(",
    ".setNormal(": ".normal(",
}


def transform_vertex_consumer(text: str) -> Tuple[str, int]:
    """Convert all `.addVertex(...)...;` chains to 1.20.1 `.vertex(...)...endVertex();`."""
    if ".addVertex(" not in text:
        return text, 0

    out: list[str] = []
    pos = 0
    count = 0

    while True:
        idx = text.find(".addVertex(", pos)
        if idx == -1:
            out.append(text[pos:])
            break

        semi = find_statement_semicolon(text, idx)
        if semi == -1:
            out.append(text[pos:])
            break

        out.append(text[pos:idx])
        stmt = text[idx:semi]

        # 1a. If `.addVertex(pose, ...)` uses PoseStack.Pose named `pose`, convert to `pose.pose()`.
        stmt = re.sub(r"\.addVertex\(\s*pose\s*,", ".addVertex(pose.pose(),", stmt)

        # 1b. If `.setNormal(pose, ...)` uses PoseStack.Pose named `pose`, convert to `pose.normal()`.
        stmt = re.sub(r"\.setNormal\(\s*pose\s*,", ".setNormal(pose.normal(),", stmt)

        # 1c. Rename all 1.21 VertexConsumer builder methods.
        for old_m, new_m in VC_METHOD_MAP.items():
            stmt = stmt.replace(old_m, new_m)

        # 1d. Append `.endVertex()` if not already present.
        if not stmt.rstrip().endswith(".endVertex()"):
            stmt = stmt + ".endVertex()"

        out.append(stmt)
        out.append(";")
        pos = semi + 1
        count += 1

    return "".join(out), count


# ---------------------------------------------------------------------------
# Transform 2: renderToBuffer & ModelPart.render (packed ARGB -> r, g, b, a)
# ---------------------------------------------------------------------------


def argb_expr_to_rgba_floats(expr: str) -> str:
    """Convert a 1.21 packed ARGB int literal or expression into `r, g, b, a` float args."""
    s = expr.strip()
    m = re.fullmatch(r"0[xX]([0-9a-fA-F]{8})", s)
    if m:
        val = int(m.group(1), 16)
        a = ((val >> 24) & 0xFF) / 255.0
        r = ((val >> 16) & 0xFF) / 255.0
        g = ((val >> 8) & 0xFF) / 255.0
        b = (val & 0xFF) / 255.0

        def fmt(v: float) -> str:
            if v == 1.0:
                return "1.0F"
            if v == 0.0:
                return "0.0F"
            return f"{v:.4f}F"

        return f"{fmt(r)}, {fmt(g)}, {fmt(b)}, {fmt(a)}"

    # Dynamic int expression: unpack inline (safe for local vars & pure bit-ops).
    wrapped = s if re.fullmatch(r"[A-Za-z_]\w*", s) else f"({s})"
    return (
        f"(({wrapped} >> 16) & 0xFF) / 255.0F, "
        f"(({wrapped} >> 8) & 0xFF) / 255.0F, "
        f"({wrapped} & 0xFF) / 255.0F, "
        f"(({wrapped} >>> 24) & 0xFF) / 255.0F"
    )


def transform_render_to_buffer(text: str) -> Tuple[str, int]:
    """Convert `renderToBuffer` overrides and callers + 5-arg `ModelPart.render` calls."""
    changes = 0

    # 2a. Method override in EntityModel subclasses:
    # public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, int color)
    def repl_override(m: re.Match[str]) -> str:
        nonlocal changes
        changes += 1
        return (
            f"public void renderToBuffer({m.group(1)}, {m.group(2)}, "
            f"{m.group(3)}, {m.group(4)}, float red, float green, float blue, float alpha)"
        )

    override_pat = re.compile(
        r"public\s+void\s+renderToBuffer\(\s*"
        r"(PoseStack\s+\w+)\s*,\s*"
        r"(VertexConsumer\s+\w+)\s*,\s*"
        r"(int\s+\w+)\s*,\s*"
        r"(int\s+\w+)\s*,\s*"
        r"int\s+(\w+)\s*\)"
    )
    if override_pat.search(text):
        color_var = override_pat.search(text).group(5)  # type: ignore[union-attr]
        text = override_pat.sub(repl_override, text)
        # Replace `..., color);` inside `.render(poseStack, ..., packedOverlay, color)`
        text = re.sub(
            rf"(\.render\([^;]+,\s*)\b{re.escape(color_var)}\s*\)",
            r"\1red, green, blue, alpha)",
            text,
        )

    # 2b. Call sites: `.renderToBuffer(...)`
    out: list[str] = []
    pos = 0
    while True:
        idx = text.find(".renderToBuffer(", pos)
        if idx == -1:
            out.append(text[pos:])
            break
        open_p = idx + len(".renderToBuffer")
        close_p = find_matching_paren(text, open_p)
        if close_p == -1:
            out.append(text[pos:])
            break
        args = split_top_level_args(text[open_p + 1 : close_p])
        out.append(text[pos:open_p + 1])
        if len(args) == 4:
            # 1.21 4-arg default-white overload -> 1.20.1 8-arg
            out.append(", ".join(args) + ", 1.0F, 1.0F, 1.0F, 1.0F")
            changes += 1
        elif len(args) == 5:
            # 1.21 5-arg packed ARGB -> 1.20.1 8-arg floats
            rgba = argb_expr_to_rgba_floats(args[4])
            out.append(", ".join(args[:4]) + ", " + rgba)
            changes += 1
        else:
            out.append(text[open_p + 1 : close_p])
        out.append(")")
        pos = close_p + 1
    text = "".join(out)

    # 2c. 5-arg ModelPart `.render(poseStack, vc, light, overlay, 0xAARRGGBB)`
    def repl_part_render(m: re.Match[str]) -> str:
        nonlocal changes
        changes += 1
        rgba = argb_expr_to_rgba_floats(m.group(2))
        return f"{m.group(1)}{rgba})"

    text = re.sub(
        r"(\.render\(\s*poseStack\s*,[^;]+,\s*)(0[xX][0-9a-fA-F]{8})\s*\)",
        repl_part_render,
        text,
    )

    return text, changes


# ---------------------------------------------------------------------------
# Transform 3: Sounds, Particles, Items, ResourceLocation, appendHoverText
# ---------------------------------------------------------------------------


def transform_misc_apis(text: str) -> Tuple[str, dict[str, int]]:
    counts = {"sounds": 0, "particles": 0, "items": 0, "rl": 0, "tooltip": 0}

    # 3a. SoundEvents.BREEZE_* (must run before generic .value() strip)
    for old_s, new_s in BREEZE_SOUND_MAP.items():
        if old_s in text:
            counts["sounds"] += text.count(old_s)
            text = text.replace(old_s, new_s)

    # 3b. Strip `.value()` from specific SoundEvents
    for se in STRIP_SOUND_VALUE:
        needle = f"SoundEvents.{se}.value()"
        if needle in text:
            counts["sounds"] += text.count(needle)
            text = text.replace(needle, f"SoundEvents.{se}")

    # 3c. 1.21-only Particles
    for old_p, new_p in PARTICLE_121_MAP.items():
        if old_p in text:
            counts["particles"] += text.count(old_p)
            text = text.replace(old_p, new_p)

    # 3d. 1.21-only Items
    for old_i, new_i in ITEM_121_MAP.items():
        if old_i in text:
            counts["items"] += text.count(old_i)
            text = text.replace(old_i, new_i)

    # 3e. ResourceLocation 1.21 static factories
    for pat, repl in (
        (r"ResourceLocation\.fromNamespaceAndPath\(", "new ResourceLocation("),
        (r"ResourceLocation\.withDefaultNamespace\(", 'new ResourceLocation("minecraft", '),
        (r"ResourceLocation\.parse\(", "new ResourceLocation("),
    ):
        text, n = re.subn(pat, repl, text)
        counts["rl"] += n

    # 3f. Item.appendHoverText(ItemStack, [Item.]TooltipContext, List<Component>, TooltipFlag)
    tt_pat = re.compile(
        r"public\s+void\s+appendHoverText\(\s*"
        r"(ItemStack\s+\w+)\s*,\s*"
        r"(?:Item\.)?TooltipContext\s+\w+\s*,\s*"
        r"(List<Component>\s+\w+)\s*,\s*"
        r"(TooltipFlag\s+\w+)\s*\)"
    )
    if tt_pat.search(text):
        text, n = tt_pat.subn(
            r"public void appendHoverText(\1, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, \2, \3)",
            text,
        )
        counts["tooltip"] += n

    return text, counts


# ---------------------------------------------------------------------------
# Manual-follow-up scanner (for Step 3 roadmap)
# ---------------------------------------------------------------------------

MANUAL_MARKERS: dict[str, str] = {
    "DataComponents / CustomData": r"\b(DataComponents|CustomData|ItemAttributeModifiers|EquipmentSlotGroup)\b",
    "Networking (CustomPacketPayload)": r"\b(CustomPacketPayload|StreamCodec|RegistryFriendlyByteBuf)\b",
    "CustomRecipe (CraftingInput / MapCodec)": r"\b(CraftingInput|MapCodec)\b",
    "HolderLookup.Provider": r"HolderLookup\.Provider",
    "Attributes.STEP_HEIGHT / PassengerAttachment": r"(Attributes\.STEP_HEIGHT|getPassengerAttachmentPoint)",
    "ArmorMaterial / ArmorItem": r"\bArmorMaterial\b",
    "Enchantment 1.21 (ResourceKey<Enchantment>)": r"(ResourceKey<Enchantment>|Registries\.ENCHANTMENT)",
    "Item.hurtAndBreak / postHurtEnemy": r"\b(hurtAndBreak|postHurtEnemy)\s*\(",
    "JukeboxSong / jukeboxPlayable": r"\b(JukeboxSong|jukeboxPlayable)\b",
    "JEI 19 (RecipeHolder / ShapedRecipePattern)": r"\b(RecipeHolder|ShapedRecipePattern)\b",
}


def scan_remaining_manual(dst_java: Path) -> dict[str, list[str]]:
    found: dict[str, list[str]] = {k: [] for k in MANUAL_MARKERS}
    for f in sorted(dst_java.rglob("*.java")):
        txt = f.read_text(encoding="utf-8", errors="ignore")
        rel = f.relative_to(dst_java).as_posix()
        for label, pat in MANUAL_MARKERS.items():
            if re.search(pat, txt):
                found[label].append(rel)
    return found


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Copy 1.21.1/common Java sources to 1.20.1/forge and run mechanical 1.20.1 codemods."
    )
    parser.add_argument(
        "--root",
        type=Path,
        default=Path(__file__).resolve().parent.parent,
        help="Repo root containing 1.21.1/common and 1.20.1/forge.",
    )
    parser.add_argument(
        "--copy",
        action="store_true",
        help="Copy 1.21.1/common/src/main/java into 1.20.1/forge/src/main/java before transforming "
             "(preserves existing com/velorise/teyvatbosses/forge/ files).",
    )
    parser.add_argument("--dry-run", action="store_true", help="Report changes without writing files.")
    args = parser.parse_args()

    src_java = args.root / "1.21.1" / "common" / "src" / "main" / "java"
    dst_java = args.root / "1.20.1" / "forge" / "src" / "main" / "java"

    if args.copy:
        if not src_java.is_dir():
            raise SystemExit(f"Source Java directory not found: {src_java}")
        copied = 0
        for src_file in sorted(src_java.rglob("*.java")):
            rel = src_file.relative_to(src_java)
            dst_file = dst_java / rel
            if not args.dry_run:
                dst_file.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src_file, dst_file)
            copied += 1
        print(f"[{'DRY-RUN' if args.dry_run else 'COPY'}] {copied} Java files synced from 1.21.1/common -> 1.20.1/forge")

    if not dst_java.is_dir():
        raise SystemExit(f"Target Java directory not found: {dst_java} (use --copy first)")

    totals = {
        "files_modified": 0,
        "vertex_chains": 0,
        "render_to_buffer": 0,
        "sounds": 0,
        "particles": 0,
        "items": 0,
        "rl": 0,
        "tooltip": 0,
    }

    target_files = sorted(src_java.rglob("*.java")) if (args.dry_run and args.copy) else sorted(dst_java.rglob("*.java"))

    for java_file in target_files:
        orig = java_file.read_text(encoding="utf-8")
        text = orig

        text, n_vc = transform_vertex_consumer(text)
        text, n_rtb = transform_render_to_buffer(text)
        text, misc = transform_misc_apis(text)

        if text != orig:
            totals["files_modified"] += 1
            totals["vertex_chains"] += n_vc
            totals["render_to_buffer"] += n_rtb
            for k, v in misc.items():
                totals[k] += v
            if not args.dry_run:
                java_file.write_text(text, encoding="utf-8", newline="\n")

    mode = "DRY-RUN" if args.dry_run else "DONE"
    print(f"[{mode}] Codemod complete across {len(target_files)} Java files:")
    print(f"  Files modified       : {totals['files_modified']}")
    print(f"  VertexConsumer chains: {totals['vertex_chains']} (+ .endVertex())")
    print(f"  renderToBuffer/render: {totals['render_to_buffer']}")
    print(f"  Sounds (Breeze/.val) : {totals['sounds']}")
    print(f"  Particles (Gust)     : {totals['particles']}")
    print(f"  Items (Breeze/Wind)  : {totals['items']}")
    print(f"  ResourceLocation     : {totals['rl']}")
    print(f"  appendHoverText      : {totals['tooltip']}")

    if not args.dry_run:
        print("\n=== Remaining Manual-Port Checklist (Step 3) ===")
        rem = scan_remaining_manual(dst_java)
        for label, files in rem.items():
            if files:
                print(f"  - {label}: {len(files)} file(s)")


if __name__ == "__main__":
    main()