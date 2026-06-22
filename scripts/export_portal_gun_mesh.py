#!/usr/bin/env python3
"""Export the edited Portal Gun Blender mesh into a lightweight runtime JSON mesh.

Run with:
  blender --background models/new_portal_gun.blend --python scripts/export_portal_gun_mesh.py -- \
    --output src/main/resources/assets/portalgun/models/entity/portal_gun_mesh.json
"""

from __future__ import annotations

import argparse
import json
import sys
from collections import defaultdict
from pathlib import Path

import bpy
from mathutils import Vector


REPO_ROOT = Path(__file__).resolve().parents[1]
DEFAULT_OUTPUT = REPO_ROOT / "src/main/resources/assets/portalgun/models/entity/portal_gun_mesh.json"
DEGENERATE_TRIANGLE_AREA = 1.0e-10
COPLANAR_NORMAL_DOT = 0.9999
COPLANAR_PLANE_EPS = 1.0e-4
COPLANAR_OVERLAP_EPS = 1.0e-4
MAX_WARNING_LINES = 20


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Export a Portal Gun .blend mesh to runtime JSON.")
    parser.add_argument("--input", help="Optional .blend file to open before exporting.")
    parser.add_argument("--output", default=str(DEFAULT_OUTPUT), help="Output JSON path.")
    argv = sys.argv[sys.argv.index("--") + 1 :] if "--" in sys.argv else []
    return parser.parse_args(argv)


def blender_to_minecraft_position(point: Vector) -> list[float]:
    return [
        round(point.x, 6),
        round(-point.z, 6),
        round(point.y, 6),
    ]


def blender_to_minecraft_normal(normal: Vector) -> list[float]:
    converted = Vector((normal.x, -normal.z, normal.y))
    if converted.length_squared > 0.0:
        converted.normalize()
    return [
        round(converted.x, 6),
        round(converted.y, 6),
        round(converted.z, 6),
    ]


def material_key(name: str) -> str:
    if name == "pg_glass_tube":
        return "glass"
    if name == "pg_glow_texture":
        return "glow"
    return "base"


def object_group(obj: bpy.types.Object, material: str) -> str:
    name = obj.name
    collection_names = {collection.name for collection in obj.users_collection}

    if name.startswith("core_"):
        return "core"
    if name.startswith("indicator_"):
        return "indicator"
    if material == "glass" or name.endswith("_glass") or name.startswith("tube"):
        return "tube"
    if name.endswith("_top_claw"):
        return "claw_top"
    if name.endswith("_right_claw"):
        return "claw_right"
    if name.endswith("_left_claw"):
        return "claw_left"
    if "Cable" in collection_names:
        if name.startswith("Socket"):
            return "base"
        if name in {"cable1_plug", "cable2_plug", "cable3_plug"}:
            return "barrel"
        return "cable"
    if "Portal Gun Base" in collection_names:
        return "base"
    if "Portal Gun Barrel" in collection_names:
        return "barrel"
    if "Portal Gun Glow" in collection_names:
        return "glow"
    return "base"


def polygon_material(mesh: bpy.types.Mesh, polygon_index: int) -> str:
    polygon = mesh.polygons[polygon_index]
    if polygon.material_index < len(mesh.materials) and mesh.materials[polygon.material_index] is not None:
        return material_key(mesh.materials[polygon.material_index].name)
    return "base"


def triangle_area(points: list[Vector]) -> float:
    return ((points[1] - points[0]).cross(points[2] - points[0])).length * 0.5


def triangle_normal(points: list[Vector]) -> Vector:
    normal = (points[1] - points[0]).cross(points[2] - points[0])
    if normal.length_squared == 0.0:
        return Vector((0.0, 1.0, 0.0))
    normal.normalize()
    return normal


def triangle_key(points: list[Vector]) -> tuple[tuple[float, float, float], ...]:
    return tuple(sorted(tuple(round(component, 6) for component in point) for point in points))


def triangle_bounds(points: list[Vector]) -> tuple[Vector, Vector]:
    return (
        Vector((min(point.x for point in points), min(point.y for point in points), min(point.z for point in points))),
        Vector((max(point.x for point in points), max(point.y for point in points), max(point.z for point in points))),
    )


def overlap_dimensions(first: tuple[Vector, Vector], second: tuple[Vector, Vector]) -> list[float]:
    first_min, first_max = first
    second_min, second_max = second
    return [
        min(first_max[i], second_max[i]) - max(first_min[i], second_min[i])
        for i in range(3)
    ]


def export_object(obj: bpy.types.Object, depsgraph: bpy.types.Depsgraph, warnings: dict) -> list[dict]:
    evaluated = obj.evaluated_get(depsgraph)
    mesh = evaluated.to_mesh()
    try:
        if len(mesh.polygons) == 0:
            return []

        mesh.calc_loop_triangles()
        uv_layer = mesh.uv_layers.active.data if mesh.uv_layers.active is not None else None
        grouped_vertices: dict[tuple[str, str], list[float]] = defaultdict(list)

        for triangle in mesh.loop_triangles:
            world_points = [
                obj.matrix_world @ mesh.vertices[mesh.loops[loop_index].vertex_index].co
                for loop_index in triangle.loops
            ]
            area = triangle_area(world_points)
            if area <= DEGENERATE_TRIANGLE_AREA:
                warnings["degenerate_triangles"][obj.name] += 1
                continue

            material = polygon_material(mesh, triangle.polygon_index)
            group = object_group(obj, material)
            blender_normal = triangle_normal(world_points)
            normal = blender_to_minecraft_normal(blender_normal)
            triangle_vertices = []
            key = triangle_key(world_points)
            duplicate_key = (group, material, key)
            if duplicate_key in warnings["seen_triangles"]:
                warnings["duplicate_triangles"][(warnings["seen_triangles"][duplicate_key], obj.name)] += 1
            else:
                warnings["seen_triangles"][duplicate_key] = obj.name
            center = sum(world_points, Vector()) / 3.0
            warnings["triangles"].append({
                "object": obj.name,
                "group": group,
                "material": material,
                "polygon": triangle.polygon_index,
                "center": center,
                "normal": blender_normal,
                "plane": blender_normal.dot(center),
                "bounds": triangle_bounds(world_points),
                "area": area,
            })

            for loop_index, world_point in zip(triangle.loops, world_points):
                position = blender_to_minecraft_position(world_point)
                uv = uv_layer[loop_index].uv if uv_layer is not None else (0.0, 1.0)
                triangle_vertices.append((position, [round(uv.x, 6), round(1.0 - uv.y, 6)], normal))

            # Minecraft's entity render types consume quads. Duplicate the last vertex
            # so arbitrary Blender triangles become degenerate quads.
            triangle_vertices.append(triangle_vertices[-1])
            vertices = grouped_vertices[(group, material)]
            for position, uv, normal in triangle_vertices:
                vertices.extend([*position, *uv, *normal])

        result = []
        for (group, material), vertices in sorted(grouped_vertices.items()):
            if vertices:
                result.append({
                    "name": obj.name,
                    "group": group,
                    "material": material,
                    "vertexStride": 8,
                    "vertices": vertices,
                })
        return result
    finally:
        evaluated.to_mesh_clear()


def warn_about_geometry(warnings: dict) -> None:
    for object_name, count in sorted(warnings["degenerate_triangles"].items()):
        print(f"Warning: skipped {count} degenerate triangle(s) in {object_name}")

    duplicate_lines = 0
    duplicate_total = sum(warnings["duplicate_triangles"].values())
    if duplicate_total:
        print(f"Warning: found {duplicate_total} exact duplicate exported triangle(s)")
        for (first, second), count in sorted(warnings["duplicate_triangles"].items()):
            if duplicate_lines >= MAX_WARNING_LINES:
                print("Warning: additional duplicate triangle warnings suppressed")
                break
            print(f"  duplicate triangle: {first} / {second} x{count}")
            duplicate_lines += 1

    coplanar_pairs = []
    triangles = warnings["triangles"]
    for i, first in enumerate(triangles):
        for second in triangles[i + 1:]:
            if first["object"] == second["object"] and first["polygon"] == second["polygon"]:
                continue
            if abs(first["normal"].dot(second["normal"])) < COPLANAR_NORMAL_DOT:
                continue
            if abs(abs(first["plane"]) - abs(second["plane"])) > COPLANAR_PLANE_EPS:
                continue
            overlaps = sorted(overlap_dimensions(first["bounds"], second["bounds"]), reverse=True)
            if len(overlaps) >= 2 and overlaps[1] > COPLANAR_OVERLAP_EPS:
                coplanar_pairs.append((first, second))

    if coplanar_pairs:
        print(f"Warning: found {len(coplanar_pairs)} near-coplanar overlapping triangle pair(s); these can z-fight in-game")
        for first, second in coplanar_pairs[:MAX_WARNING_LINES]:
            print(
                "  coplanar overlap: "
                f"{first['object']}[{first['group']}] / {second['object']}[{second['group']}] "
                f"areas={first['area']:.8f},{second['area']:.8f}"
            )
        if len(coplanar_pairs) > MAX_WARNING_LINES:
            print("Warning: additional coplanar overlap warnings suppressed")


def export_mesh(output_path: Path) -> None:
    depsgraph = bpy.context.evaluated_depsgraph_get()
    warnings = {
        "degenerate_triangles": defaultdict(int),
        "duplicate_triangles": defaultdict(int),
        "seen_triangles": {},
        "triangles": [],
    }
    objects = []
    for obj in sorted((obj for obj in bpy.data.objects if obj.type == "MESH"), key=lambda item: item.name):
        objects.extend(export_object(obj, depsgraph, warnings))

    vertex_count = sum(len(obj["vertices"]) // obj["vertexStride"] for obj in objects)
    output = {
        "format": "portalgun_mesh_v1",
        "source": bpy.data.filepath,
        "coordinateSpace": "minecraft_model_units",
        "objects": objects,
        "stats": {
            "objects": len(objects),
            "vertices": vertex_count,
            "quads": vertex_count // 4,
        },
    }

    output_path.parent.mkdir(parents=True, exist_ok=True)
    output_path.write_text(json.dumps(output, indent=2), encoding="utf-8")
    warn_about_geometry(warnings)
    print(f"Exported {len(objects)} mesh objects, {vertex_count // 4} quads to {output_path}")


def main() -> None:
    args = parse_args()
    if args.input:
        bpy.ops.wm.open_mainfile(filepath=str(Path(args.input).resolve()))
    export_mesh(Path(args.output).resolve())


if __name__ == "__main__":
    main()
