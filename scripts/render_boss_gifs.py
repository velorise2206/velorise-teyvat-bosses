#!/usr/bin/env python3
"""
Render 30 FPS 360-degree turntable GIF previews of the current in-code boss models
into docs/boss_gifs/<boss>.gif.

Parses the live Java *Model.java files directly (including PartPose hierarchy,
CubeDeformation, per-bone scales in resetPose(), and Mojang box UV mapping) and
composites entity + emissive textures onto crisp pixel-art 3D renders.

Usage:
    python scripts/render_boss_gifs.py                  # render all 8 bosses
    python scripts/render_boss_gifs.py --boss jadeplume_terrorshroom
    python scripts/render_boss_gifs.py --size 360 --frames 90 --fps 30
"""

from __future__ import annotations

import argparse
import math
import os
import re
import time
from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict, List, Optional, Tuple

import numpy as np
from PIL import Image


ROOT = Path(__file__).resolve().parent.parent
MODEL_DIR = ROOT / "1.21.1" / "common" / "src" / "main" / "java" / "com" / "velorise" / "teyvatbosses" / "client" / "model"
TEX_DIR = ROOT / "shared-resources" / "assets" / "velorise_teyvat_bosses" / "textures" / "entity"
OUT_DIR = ROOT / "docs" / "boss_gifs"


BOSS_CONFIGS = [
    {
        "id": "anemo_hypostasis",
        "model": "AnemoHypostasisModel.java",
        "texture": "anemo_hypostasis.png",
        "emissive": "anemo_hypostasis_emissive.png",
        "bg": (18, 28, 30),
    },
    {
        "id": "cryo_regisvine",
        "model": "CryoRegisvineModel.java",
        "texture": "cryo_regisvine_boss.png",
        "emissive": "cryo_regisvine_boss_emissive.png",
        "bg": (14, 22, 48),
        "hide_bones": ["frost_ring"],
    },
    {
        "id": "ruin_guard",
        "model": "RuinGuardModel.java",
        "texture": "ruin_guard_boss.png",
        "emissive": "ruin_guard_boss_emissive.png",
        "bg": (26, 22, 18),
    },
    {
        "id": "ruin_nautilus",
        "model": "RuinNautilusModel.java",
        "texture": "ruin_nautilus_boss.png",
        "emissive": "ruin_nautilus_boss_emissive.png",
        "bg": (16, 24, 32),
    },
    {
        "id": "primo_geovishap",
        "model": "PrimoGeovishapModel.java",
        "texture": "primo_geovishap_boss.png",
        "emissive": "primo_geovishap_boss_emissive.png",
        "bg": (28, 24, 18),
    },
    {
        "id": "goldflame_qucusaur",
        "model": "GoldflameQucusaurModel.java",
        "texture": "goldflame_qucusaur.png",
        "emissive": "goldflame_qucusaur_emissive.png",
        "bg": (32, 18, 16),
    },
    {
        "id": "jadeplume_terrorshroom",
        "model": "JadeplumeTerrorshroomModel.java",
        "texture": "jadeplume_terrorshroom.png",
        "emissive": "jadeplume_terrorshroom_emissive.png",
        "bg": (16, 28, 20),
    },
    {
        "id": "thunder_manifestation",
        "model": "ThunderManifestationModel.java",
        "texture": "thunder_manifestation.png",
        "emissive": "thunder_manifestation_emissive.png",
        "bg": (22, 16, 32),
    },
    {
        "id": "hydro_tulpa",
        "model": "HydroTulpaModel.java",
        "texture": "hydro_tulpa.png",
        "emissive": "hydro_tulpa_emissive.png",
        "bg": (14, 24, 38),
        "hide_bones": ["weapon_sword", "weapon_hammer", "weapon_spear"],
    },
]


@dataclass
class BoxSpec:
    x: float
    y: float
    z: float
    dx: float
    dy: float
    dz: float
    u: float
    v: float
    inflate: float = 0.0
    mirror: bool = False
    inflate_y: Optional[float] = None
    inflate_z: Optional[float] = None


@dataclass
class BoneNode:
    name: str
    offset: Tuple[float, float, float] = (0.0, 0.0, 0.0)
    rot: Tuple[float, float, float] = (0.0, 0.0, 0.0)
    scale: Tuple[float, float, float] = (1.0, 1.0, 1.0)
    boxes: List[BoxSpec] = field(default_factory=list)
    children: List["BoneNode"] = field(default_factory=list)


def _eval_float(expr: str) -> float:
    expr = expr.strip()
    expr = re.sub(r"(\d(?:\.\d*)?|\.\d+)[fFdD]\b", r"\1", expr)
    expr = expr.replace("inflate", "0.0")
    expr = expr.replace("CubeDeformation.NONE", "0.0")
    if not expr:
        return 0.0
    return float(eval(expr, {"__builtins__": {}}, {"math": math, "Mth": math}))


def _split_top_level_args(s: str) -> List[str]:
    args = []
    depth = 0
    cur = []
    for ch in s:
        if ch in "([{":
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
    if cur:
        args.append("".join(cur).strip())
    return args


def _find_matching_paren(text: str, open_idx: int) -> int:
    depth = 0
    for i in range(open_idx, len(text)):
        c = text[i]
        if c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
            if depth == 0:
                return i
    return -1


def _parse_cubelist(expr: str) -> List[BoxSpec]:
    boxes: List[BoxSpec] = []
    cur_u, cur_v = 0.0, 0.0
    mirror = False
    pos = 0
    pattern = re.compile(r"\.(texOffs|mirror|addBox)\s*\(")
    while True:
        m = pattern.search(expr, pos)
        if not m:
            break
        kind = m.group(1)
        open_p = expr.find("(", m.start())
        close_p = _find_matching_paren(expr, open_p)
        if close_p < 0:
            break
        args = _split_top_level_args(expr[open_p + 1 : close_p])
        if kind == "texOffs" and len(args) >= 2:
            cur_u = _eval_float(args[0])
            cur_v = _eval_float(args[1])
        elif kind == "mirror":
            mirror = (len(args) == 0) or (args[0].lower() == "true")
        elif kind == "addBox" and len(args) >= 6:
            x = _eval_float(args[0])
            y = _eval_float(args[1])
            z = _eval_float(args[2])
            dx = _eval_float(args[3])
            dy = _eval_float(args[4])
            dz = _eval_float(args[5])
            inf = 0.0
            inf_y = None
            inf_z = None
            if len(args) >= 7:
                a6 = args[6]
                cm = re.search(r"new\s+CubeDeformation\s*\(([^)]+)\)", a6)
                if cm:
                    cargs = _split_top_level_args(cm.group(1))
                    inf = _eval_float(cargs[0])
                    if len(cargs) >= 3:
                        inf_y = _eval_float(cargs[1])
                        inf_z = _eval_float(cargs[2])
                elif "NONE" not in a6:
                    try:
                        inf = _eval_float(a6)
                    except Exception:
                        inf = 0.0
            boxes.append(BoxSpec(x, y, z, dx, dy, dz, cur_u, cur_v, inf, mirror, inf_y, inf_z))
        pos = close_p + 1
    return boxes


def _parse_part_pose(expr: str) -> Tuple[Tuple[float, float, float], Tuple[float, float, float]]:
    expr = expr.strip()
    if expr == "PartPose.ZERO":
        return (0.0, 0.0, 0.0), (0.0, 0.0, 0.0)
    m = re.match(r"PartPose\.(offset|offsetAndRotation)\s*\((.*)\)$", expr, re.S)
    if not m:
        return (0.0, 0.0, 0.0), (0.0, 0.0, 0.0)
    kind = m.group(1)
    args = _split_top_level_args(m.group(2))
    ox = _eval_float(args[0]) if len(args) > 0 else 0.0
    oy = _eval_float(args[1]) if len(args) > 1 else 0.0
    oz = _eval_float(args[2]) if len(args) > 2 else 0.0
    if kind == "offsetAndRotation" and len(args) >= 6:
        rx = _eval_float(args[3])
        ry = _eval_float(args[4])
        rz = _eval_float(args[5])
        return (ox, oy, oz), (rx, ry, rz)
    return (ox, oy, oz), (0.0, 0.0, 0.0)


def _parse_anemo_loops(java_src: str, nodes: Dict[str, BoneNode]) -> None:
    """Handle AnemoHypostasisModel's shellOffsets / miniOffsets loops."""
    body_pivot = nodes.get("body_pivot")
    if body_pivot is None:
        return
    shell_ring = nodes.get("shell_ring")
    sm = re.search(r"shellOffsets\s*=\s*\{(.*?)\};", java_src, re.S)
    if sm and shell_ring is not None:
        rows = re.findall(r"\{([^}]+)\}", sm.group(1))
        for i, row in enumerate(rows):
            vals = [_eval_float(v) for v in row.split(",")]
            if len(vals) >= 5:
                b = BoneNode(
                    name=f"shell_{i}",
                    offset=(vals[0], vals[1], vals[2]),
                    boxes=[BoxSpec(-8.0, -8.0, -8.0, 16.0, 16.0, 16.0, vals[3], vals[4])],
                )
                shell_ring.children.append(b)
                nodes[b.name] = b

    mm = re.search(r"miniOffsets\s*=\s*\{(.*?)\};", java_src, re.S)
    if mm:
        rows = re.findall(r"\{([^}]+)\}", mm.group(1))
        for i, row in enumerate(rows):
            vals = [_eval_float(v) for v in row.split(",")]
            if len(vals) >= 3:
                b = BoneNode(
                    name=f"mini_{i}",
                    offset=(vals[0], vals[1], vals[2]),
                    boxes=[BoxSpec(-2.0, -2.0, -2.0, 4.0, 4.0, 4.0, 80.0, 64.0)],
                )
                body_pivot.children.append(b)
                nodes[b.name] = b


def parse_java_model(java_path: Path) -> Tuple[BoneNode, int, int]:
    src = java_path.read_text(encoding="utf-8")
    # Strip // comments
    src_clean = re.sub(r"//[^\n]*", "", src)

    # Texture size
    tex_w, tex_h = 64, 64
    lm = re.search(r"LayerDefinition\.create\s*\(\s*\w+\s*,\s*(\d+)\s*,\s*(\d+)\s*\)", src_clean)
    if lm:
        tex_w, tex_h = int(lm.group(1)), int(lm.group(2))

    root_bone = BoneNode(name="__mesh_root__")
    nodes: Dict[str, BoneNode] = {"__mesh_root__": root_bone}
    var_to_bone: Dict[str, BoneNode] = {"rootDef": root_bone}

    # Check if model uses build_<bone>(parentVar, inflate) methods
    build_methods: Dict[str, Tuple[str, str]] = {}
    for bm in re.finditer(
        r"private\s+static\s+PartDefinition\s+(build_\w+)\s*\(\s*PartDefinition\s+(\w+)\s*(?:,\s*float\s+\w+\s*)?\)\s*\{",
        src_clean,
    ):
        mname, param = bm.group(1), bm.group(2)
        brace_open = bm.end() - 1
        depth = 0
        end_idx = brace_open
        for i in range(brace_open, len(src_clean)):
            if src_clean[i] == "{":
                depth += 1
            elif src_clean[i] == "}":
                depth -= 1
                if depth == 0:
                    end_idx = i
                    break
        build_methods[mname] = (param, src_clean[brace_open + 1 : end_idx])

    def parse_block(block_text: str, local_vars: Dict[str, BoneNode]) -> None:
        # Collect any CubeListBuilder variable statements in this block (e.g. `cubes = ...; cubes.texOffs(...).addBox(...);`)
        cube_vars: Dict[str, List[BoxSpec]] = {}
        for cm_var in re.finditer(r"CubeListBuilder\s+(\w+)\s*=\s*(CubeListBuilder\.create\(\)[^;]*);", block_text, re.S):
            cube_vars[cm_var.group(1)] = _parse_cubelist(cm_var.group(2))
        for cm_stmt in re.finditer(r"\b(\w+)\s*((?:\.(?:texOffs|mirror|addBox)\s*\([^;]*\))+)\s*;", block_text, re.S):
            vname = cm_stmt.group(1)
            if vname in cube_vars:
                cube_vars[vname].extend(_parse_cubelist(cm_stmt.group(2)))

        # Walk statements in order: addOrReplaceChild(...) and build_*(parentVar, ...)
        stmt_re = re.compile(
            r"(?:(PartDefinition)\s+(\w+)\s*=\s*)?(\w+)\.addOrReplaceChild\s*\("
            r"|(?:(PartDefinition)\s+(\w+)\s*=\s*)?(build_\w+)\s*\("
        )
        idx = 0
        while True:
            m = stmt_re.search(block_text, idx)
            if not m:
                break
            open_p = block_text.find("(", m.start())
            close_p = _find_matching_paren(block_text, open_p)
            if close_p < 0:
                break
            if m.group(3):  # addOrReplaceChild
                out_var = m.group(2)
                parent_var = m.group(3)
                args = _split_top_level_args(block_text[open_p + 1 : close_p])
                if len(args) >= 3:
                    name_m = re.match(r'^"([^"]+)"$', args[0])
                    if name_m:
                        bname = name_m.group(1)
                        arg1 = args[1].strip()
                        boxes = cube_vars[arg1] if arg1 in cube_vars else _parse_cubelist(arg1)
                        offset, rot = _parse_part_pose(args[2])
                        parent_node = local_vars.get(parent_var)
                        if parent_node is not None:
                            node = BoneNode(name=bname, offset=offset, rot=rot, boxes=boxes)
                            parent_node.children.append(node)
                            nodes[bname] = node
                            if out_var:
                                local_vars[out_var] = node
            else:  # build_*(parentVar, ...)
                out_var = m.group(5)
                mname = m.group(6)
                args = _split_top_level_args(block_text[open_p + 1 : close_p])
                if mname in build_methods and args:
                    par_v = args[0].strip()
                    param_name, mbody = build_methods[mname]
                    par_node = local_vars.get(par_v, root_bone)
                    sub_vars = {param_name: par_node}
                    parse_block(mbody, sub_vars)
                    if out_var and "part" in sub_vars:
                        local_vars[out_var] = sub_vars["part"]
            idx = close_p + 1

    # Walk createLayer(float inflate) if present, otherwise createBodyLayer()
    cm = re.search(r"\bcreateLayer\s*\([^)]*\)\s*\{", src_clean)
    if cm is None:
        cm = re.search(r"\bcreateBodyLayer\s*\([^)]*\)\s*\{", src_clean)
    if cm:
        brace_open = cm.end() - 1
        depth = 0
        end_idx = brace_open
        for i in range(brace_open, len(src_clean)):
            if src_clean[i] == "{":
                depth += 1
            elif src_clean[i] == "}":
                depth -= 1
                if depth == 0:
                    end_idx = i
                    break
        layer_body = src_clean[brace_open + 1 : end_idx]
        # Register any rootDef / partDef variable name used with mesh.getRoot()
        rm = re.search(r"PartDefinition\s+(\w+)\s*=\s*\w+\.getRoot\s*\(\s*\)", layer_body)
        if rm:
            var_to_bone[rm.group(1)] = root_bone
        parse_block(layer_body, var_to_bone)
        if not build_methods:
            _parse_anemo_loops(src_clean, nodes)

    # Parse any applyBoneScale("name", sx, sy, sz) from resetPose()
    for sm in re.finditer(r'applyBoneScale\s*\(\s*"([^"]+)"\s*,\s*([^,]+)\s*,\s*([^,]+)\s*,\s*([^)]+)\)', src_clean):
        bname = sm.group(1)
        if bname in nodes:
            nodes[bname].scale = (_eval_float(sm.group(2)), _eval_float(sm.group(3)), _eval_float(sm.group(4)))

    return root_bone, tex_w, tex_h


def _rot_x(a: float) -> np.ndarray:
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]], dtype=np.float32)


def _rot_y(a: float) -> np.ndarray:
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]], dtype=np.float32)


def _rot_z(a: float) -> np.ndarray:
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]], dtype=np.float32)


def _trans(x: float, y: float, z: float) -> np.ndarray:
    m = np.eye(4, dtype=np.float32)
    m[0, 3], m[1, 3], m[2, 3] = x, y, z
    return m


def _scale_mat(sx: float, sy: float, sz: float) -> np.ndarray:
    return np.diag([sx, sy, sz, 1.0]).astype(np.float32)


def build_triangles(root_bone: BoneNode, tex_w: int, tex_h: int):
    """
    Flatten all boxes into world-space triangles (in MC model units / 16 -> blocks, Y-up).
    Returns:
        verts: (N, 3, 3) float32
        uvs:   (N, 3, 2) float32 normalized [0..1]
        shade: (N,) float32 directional brightness factor
    """
    all_verts = []
    all_uvs = []

    def walk(node: BoneNode, parent_mat: np.ndarray) -> None:
        ox, oy, oz = node.offset
        rx, ry, rz = node.rot
        sx, sy, sz = node.scale
        # Mojang ModelPart.translateAndRotate order: T -> Rz -> Ry -> Rx -> Scale
        m = parent_mat @ _trans(ox / 16.0, oy / 16.0, oz / 16.0) @ _rot_z(rz) @ _rot_y(ry) @ _rot_x(rx) @ _scale_mat(sx, sy, sz)

        for box in node.boxes:
            inf_x = box.inflate
            inf_y = box.inflate if box.inflate_y is None else box.inflate_y
            inf_z = box.inflate if box.inflate_z is None else box.inflate_z
            x0 = (box.x - inf_x) / 16.0
            y0 = (box.y - inf_y) / 16.0
            z0 = (box.z - inf_z) / 16.0
            x1 = (box.x + box.dx + inf_x) / 16.0
            y1 = (box.y + box.dy + inf_y) / 16.0
            z1 = (box.z + box.dz + inf_z) / 16.0

            w = box.dx
            h = box.dy
            d = box.dz
            u, v = box.u, box.v

            # 8 corners in local bone space (MC Y-down)
            c000 = np.array([x0, y0, z0, 1.0], dtype=np.float32)
            c100 = np.array([x1, y0, z0, 1.0], dtype=np.float32)
            c110 = np.array([x1, y1, z0, 1.0], dtype=np.float32)
            c010 = np.array([x0, y1, z0, 1.0], dtype=np.float32)
            c001 = np.array([x0, y0, z1, 1.0], dtype=np.float32)
            c101 = np.array([x1, y0, z1, 1.0], dtype=np.float32)
            c111 = np.array([x1, y1, z1, 1.0], dtype=np.float32)
            c011 = np.array([x0, y1, z1, 1.0], dtype=np.float32)

            def xf(pt):
                p = m @ pt
                # Convert MC Y-down (ground at Y=24/16 = 1.5) to Y-up (ground at Y=0)
                return np.array([p[0], 1.5 - p[1], -p[2]], dtype=np.float32)

            p000, p100, p110, p010 = xf(c000), xf(c100), xf(c110), xf(c010)
            p001, p101, p111, p011 = xf(c001), xf(c101), xf(c111), xf(c011)

            def uv_rect(ua, va, ub, vb):
                if box.mirror:
                    ua, ub = ub, ua
                return [
                    (ua / tex_w, va / tex_h),
                    (ub / tex_w, va / tex_h),
                    (ub / tex_w, vb / tex_h),
                    (ua / tex_w, vb / tex_h),
                ]

            # Mojang standard 6 faces: (4 vertices, 4 UVs)
            faces = [
                # UP (y = y0 in MC -> top)
                ([p001, p101, p100, p000], uv_rect(u + d, v, u + d + w, v + d)),
                # DOWN (y = y1 in MC -> bottom)
                ([p010, p110, p111, p011], uv_rect(u + d + w, v + d, u + d + 2 * w, v)),
                # NORTH (z = z0 -> -Z MC = +Z Y-up)
                ([p000, p100, p110, p010], uv_rect(u + d, v + d, u + d + w, v + d + h)),
                # SOUTH (z = z1 -> +Z MC = -Z Y-up)
                ([p101, p001, p011, p111], uv_rect(u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h)),
                # EAST (x = x1)
                ([p100, p101, p111, p110], uv_rect(u, v + d, u + d, v + d + h)),
                # WEST (x = x0)
                ([p001, p000, p010, p011], uv_rect(u + d + w, v + d, u + 2 * d + w, v + d + h)),
            ]

            for quad_pts, quad_uvs in faces:
                all_verts.append([quad_pts[0], quad_pts[1], quad_pts[2]])
                all_verts.append([quad_pts[0], quad_pts[2], quad_pts[3]])
                all_uvs.append([quad_uvs[0], quad_uvs[1], quad_uvs[2]])
                all_uvs.append([quad_uvs[0], quad_uvs[2], quad_uvs[3]])

        for ch in node.children:
            walk(ch, m)

    walk(root_bone, np.eye(4, dtype=np.float32))
    return np.array(all_verts, dtype=np.float32), np.array(all_uvs, dtype=np.float32)


def composite_boss_texture(tex_path: Path, emissive_path: Optional[Path]) -> Tuple[np.ndarray, np.ndarray]:
    """Load RGBA texture and optional emissive map (returns base_rgba uint8, emissive_mask bool)."""
    base = np.array(Image.open(tex_path).convert("RGBA"), dtype=np.uint8)
    em_mask = np.zeros((base.shape[0], base.shape[1]), dtype=bool)
    if emissive_path is not None and emissive_path.exists():
        em = np.array(Image.open(emissive_path).convert("RGBA"), dtype=np.uint8)
        if em.shape[:2] != base.shape[:2]:
            em = np.array(Image.fromarray(em).resize((base.shape[1], base.shape[0]), Image.NEAREST), dtype=np.uint8)
        mask = em[:, :, 3] > 20
        em_mask |= mask
        # Alpha-blend emissive over base for crisp preview
        a = (em[:, :, 3:4].astype(np.float32)) / 255.0
        blended = base[:, :, :3].astype(np.float32) * (1.0 - a) + em[:, :, :3].astype(np.float32) * a
        base[:, :, :3] = np.clip(blended, 0, 255).astype(np.uint8)
        base[:, :, 3] = np.maximum(base[:, :, 3], em[:, :, 3])
    return base, em_mask


def render_frame(
    verts: np.ndarray,
    uvs: np.ndarray,
    tex: np.ndarray,
    em_mask: np.ndarray,
    yaw_rad: float,
    pitch_rad: float,
    center: np.ndarray,
    scale_px: float,
    img_size: int,
    bg_rgb: Tuple[int, int, int],
) -> Image.Image:
    cy, sy = math.cos(yaw_rad), math.sin(yaw_rad)
    cp, sp = math.cos(pitch_rad), math.sin(pitch_rad)

    # Rotate around center
    p = verts - center[None, None, :]
    x1 = p[:, :, 0] * cy + p[:, :, 2] * sy
    z1 = -p[:, :, 0] * sy + p[:, :, 2] * cy
    y1 = p[:, :, 1]

    y2 = y1 * cp - z1 * sp
    z2 = y1 * sp + z1 * cp
    x2 = x1

    # Orthographic projection with slight depth perspective feel
    sx = x2 * scale_px + img_size * 0.5
    sy_px = -y2 * scale_px + img_size * 0.53
    sz = z2

    # Face normals for subtle directional shading
    v0 = np.stack([x2[:, 0], y2[:, 0], z2[:, 0]], axis=1)
    v1 = np.stack([x2[:, 1], y2[:, 1], z2[:, 1]], axis=1)
    v2 = np.stack([x2[:, 2], y2[:, 2], z2[:, 2]], axis=1)
    nrm = np.cross(v1 - v0, v2 - v0)
    nlen = np.linalg.norm(nrm, axis=1, keepdims=True)
    valid_tri = nlen[:, 0] > 1e-6
    nrm = np.where(valid_tri[:, None], nrm / np.maximum(nlen, 1e-6), 0.0)
    light_dir = np.array([0.35, 0.72, 0.60], dtype=np.float32)
    light_dir /= np.linalg.norm(light_dir)
    shade_arr = 0.62 + 0.38 * np.abs(np.sum(nrm * light_dir[None, :], axis=1))

    # Ground shadow ellipse + subtle radial backdrop
    img = np.empty((img_size, img_size, 3), dtype=np.float32)
    img[:, :] = np.array(bg_rgb, dtype=np.float32)
    yy, xx = np.mgrid[0:img_size, 0:img_size]
    dist_c = np.sqrt(((xx - img_size * 0.5) / (img_size * 0.55)) ** 2 + ((yy - img_size * 0.5) / (img_size * 0.55)) ** 2)
    glow = np.clip(1.0 - dist_c, 0.0, 1.0)[:, :, None] * 14.0
    img = np.clip(img + glow, 0, 255)
    img_u8 = img.astype(np.uint8)
    zbuf = np.full((img_size, img_size), -1e9, dtype=np.float32)

    th, tw = tex.shape[0], tex.shape[1]

    # Bounding boxes of triangles
    minx = np.maximum(0, np.floor(np.min(sx, axis=1)).astype(np.int32))
    maxx = np.minimum(img_size - 1, np.ceil(np.max(sx, axis=1)).astype(np.int32))
    miny = np.maximum(0, np.floor(np.min(sy_px, axis=1)).astype(np.int32))
    maxy = np.minimum(img_size - 1, np.ceil(np.max(sy_px, axis=1)).astype(np.int32))

    for i in range(len(verts)):
        if not valid_tri[i]:
            continue
        x0i, x1i, y0i, y1i = int(minx[i]), int(maxx[i]), int(miny[i]), int(maxy[i])
        if x0i > x1i or y0i > y1i:
            continue

        ax, ay = sx[i, 0], sy_px[i, 0]
        bx, by = sx[i, 1], sy_px[i, 1]
        cx, cy_v = sx[i, 2], sy_px[i, 2]
        denom = (by - cy_v) * (ax - cx) + (cx - bx) * (ay - cy_v)
        if abs(denom) < 1e-5:
            continue

        px = np.arange(x0i, x1i + 1, dtype=np.float32)[None, :] + 0.5
        py = np.arange(y0i, y1i + 1, dtype=np.float32)[:, None] + 0.5

        w0 = ((by - cy_v) * (px - cx) + (cx - bx) * (py - cy_v)) / denom
        w1 = ((cy_v - ay) * (px - cx) + (ax - cx) * (py - cy_v)) / denom
        w2 = 1.0 - w0 - w1

        inside = (w0 >= -1e-4) & (w1 >= -1e-4) & (w2 >= -1e-4)
        if not np.any(inside):
            continue

        pz = w0 * sz[i, 0] + w1 * sz[i, 1] + w2 * sz[i, 2]
        z_patch = zbuf[y0i : y1i + 1, x0i : x1i + 1]
        vis = inside & (pz > z_patch)
        if not np.any(vis):
            continue

        pu = w0 * uvs[i, 0, 0] + w1 * uvs[i, 1, 0] + w2 * uvs[i, 2, 0]
        pv = w0 * uvs[i, 0, 1] + w1 * uvs[i, 1, 1] + w2 * uvs[i, 2, 1]

        tx = np.clip((pu * tw).astype(np.int32), 0, tw - 1)
        ty = np.clip((pv * th).astype(np.int32), 0, th - 1)

        rgba = tex[ty, tx]
        opaque = rgba[:, :, 3] >= 32
        draw = vis & opaque
        if not np.any(draw):
            continue

        z_patch[draw] = pz[draw]
        is_em = em_mask[ty, tx]
        sh = np.where(is_em, 1.0, shade_arr[i])[:, :, None]
        rgb = np.clip(rgba[:, :, :3].astype(np.float32) * sh, 0, 255).astype(np.uint8)
        patch = img_u8[y0i : y1i + 1, x0i : x1i + 1]
        patch[draw] = rgb[draw]

    return Image.fromarray(img_u8, mode="RGB")


def render_boss_gif(cfg: dict, size: int, frames: int, fps: int) -> Path:
    t0 = time.time()
    model_path = MODEL_DIR / cfg["model"]
    tex_path = TEX_DIR / cfg["texture"]
    em_path = TEX_DIR / cfg["emissive"] if cfg["emissive"] else None

    root_bone, tex_w, tex_h = parse_java_model(model_path)
    hide_bones = set(cfg.get("hide_bones", []))
    if hide_bones:
        def _prune(node):
            node.children = [c for c in node.children if c.name not in hide_bones]
            for c in node.children:
                _prune(c)
        _prune(root_bone)
    verts, uvs = build_triangles(root_bone, tex_w, tex_h)
    tex, em_mask = composite_boss_texture(tex_path, em_path)

    if len(verts) == 0:
        raise RuntimeError(f"No geometry parsed for {cfg['id']} ({model_path})")

    flat = verts.reshape(-1, 3)
    bmin = flat.min(axis=0)
    bmax = flat.max(axis=0)
    center = 0.5 * (bmin + bmax)
    # Fit bounding sphere into frame cleanly
    max_r = float(np.max(np.linalg.norm(flat - center[None, :], axis=1)))
    scale_px = (size * 0.42) / max(max_r, 0.5)
    pitch = math.radians(-18.0)

    rendered: List[Image.Image] = []
    for f in range(frames):
        yaw = (2.0 * math.pi * f) / frames + math.radians(32.0)
        im = render_frame(verts, uvs, tex, em_mask, yaw, pitch, center, scale_px, size, cfg["bg"])
        rendered.append(im.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE))

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    out_path = OUT_DIR / f"{cfg['id']}.gif"
    duration_ms = max(20, int(round(1000.0 / fps)))
    rendered[0].save(
        out_path,
        save_all=True,
        append_images=rendered[1:],
        duration=duration_ms,
        loop=0,
        optimize=True,
    )
    dt = time.time() - t0
    print(f"[OK] {cfg['id']}: {len(verts)} tris, {frames}f @ {fps}fps -> {out_path.relative_to(ROOT)} ({dt:.1f}s)")
    return out_path


def main() -> None:
    parser = argparse.ArgumentParser(description="Render 30fps 3D GIFs of current boss models in code.")
    parser.add_argument("--boss", type=str, default="all", help="Boss ID or 'all' (default: all)")
    parser.add_argument("--size", type=int, default=320, help="Square frame size in px (default: 320)")
    parser.add_argument("--frames", type=int, default=90, help="Total frames per loop (default: 90 = 3s @ 30fps)")
    parser.add_argument("--fps", type=int, default=30, help="Target FPS (default: 30)")
    args = parser.parse_args()

    targets = BOSS_CONFIGS if args.boss == "all" else [c for c in BOSS_CONFIGS if c["id"] == args.boss]
    if not targets:
        valid = ", ".join(c["id"] for c in BOSS_CONFIGS)
        raise SystemExit(f"Unknown boss '{args.boss}'. Valid IDs: {valid}")

    t_all = time.time()
    for cfg in targets:
        render_boss_gif(cfg, args.size, args.frames, args.fps)
    print(f"Done in {time.time() - t_all:.1f}s -> {OUT_DIR}")


if __name__ == "__main__":
    main()
