#!/usr/bin/env python3
"""Export the current PortalGunModel cuboid mesh to a Blender file.

Run with:
  blender --background --python scripts/export_portal_gun_blend.py -- --output build/exported/portal_gun.blend
"""

from __future__ import annotations

import argparse
import math
import re
import sys
from dataclasses import dataclass
from pathlib import Path

import bpy
from mathutils import Matrix, Vector


REPO_ROOT = Path(__file__).resolve().parents[1]
MODEL_SOURCE = REPO_ROOT / "src/main/java/github/meloweh/portalgun/client/model/PortalGunModel.java"
BASE_TEXTURE = REPO_ROOT / "src/main/resources/assets/portalgun/textures/model/pg.png"
GLOW_TEXTURE = REPO_ROOT / "src/main/resources/assets/portalgun/textures/model/pg_glow.png"
TEXTURE_WIDTH = 128.0
TEXTURE_HEIGHT = 128.0
MODEL_SCALE = 1.0 / 16.0


@dataclass(frozen=True)
class ModelPart:
    var_name: str
    name: str
    parent_var: str
    u: int
    v: int
    x: float
    y: float
    z: float
    dx: float
    dy: float
    dz: float
    px: float
    py: float
    pz: float
    x_rot: float
    y_rot: float
    z_rot: float


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Export PortalGunModel.java to a Blender file.")
    parser.add_argument(
        "--output",
        default=str(REPO_ROOT / "build/exported/portal_gun.blend"),
        help="Output .blend file path.",
    )
    argv = sys.argv[sys.argv.index("--") + 1 :] if "--" in sys.argv else []
    return parser.parse_args(argv)


def parse_float(value: str) -> float:
    return float(value.strip().rstrip("FfDd"))


def parse_model_parts() -> list[ModelPart]:
    source = MODEL_SOURCE.read_text(encoding="utf-8")
    pattern = re.compile(
        r"PartDefinition\s+(\w+)\s*=\s*addPart\(\s*(\w+)\s*,\s*\"([^\"]+)\"\s*,\s*([^)]+)\);"
    )
    parts: list[ModelPart] = []
    for match in pattern.finditer(source):
        var_name, parent_var, name, raw_values = match.groups()
        values = [value.strip() for value in raw_values.split(",")]
        if len(values) != 14:
            raise ValueError(f"Unexpected addPart argument count for {name}: {len(values)}")
        u = int(parse_float(values[0]))
        v = int(parse_float(values[1]))
        floats = [parse_float(value) for value in values[2:]]
        parts.append(ModelPart(var_name, name, parent_var, u, v, *floats))
    if not parts:
        raise ValueError(f"No addPart definitions found in {MODEL_SOURCE}")
    return parts


def mc_pose_matrix(part: ModelPart) -> Matrix:
    return (
        Matrix.Translation(Vector((part.px, part.py, part.pz)))
        @ Matrix.Rotation(part.z_rot, 4, "Z")
        @ Matrix.Rotation(part.y_rot, 4, "Y")
        @ Matrix.Rotation(part.x_rot, 4, "X")
    )


def mc_to_blender(point: Vector) -> tuple[float, float, float]:
    return (
        point.x * MODEL_SCALE,
        point.z * MODEL_SCALE,
        -point.y * MODEL_SCALE,
    )


def uv_point(u: float, v: float) -> tuple[float, float]:
    return (u / TEXTURE_WIDTH, 1.0 - (v / TEXTURE_HEIGHT))


def cube_face_uvs(part: ModelPart) -> dict[str, list[tuple[float, float]]]:
    u = float(part.u)
    v = float(part.v)
    dx = float(part.dx)
    dy = float(part.dy)
    dz = float(part.dz)

    rects = {
        "west": (u, v + dz, u + dz, v + dz + dy),
        "east": (u + dz + dx, v + dz, u + dz + dx + dz, v + dz + dy),
        "up": (u + dz, v, u + dz + dx, v + dz),
        "down": (u + dz + dx, v, u + dz + dx + dx, v + dz),
        "north": (u + dz, v + dz, u + dz + dx, v + dz + dy),
        "south": (u + dz + dx + dz, v + dz, u + dz + dx + dz + dx, v + dz + dy),
    }

    return {
        name: [
            uv_point(u0, v1),
            uv_point(u1, v1),
            uv_point(u1, v0),
            uv_point(u0, v0),
        ]
        for name, (u0, v0, u1, v1) in rects.items()
    }


def ensure_collection(name: str) -> bpy.types.Collection:
    collection = bpy.data.collections.get(name)
    if collection is None:
        collection = bpy.data.collections.new(name)
        bpy.context.scene.collection.children.link(collection)
    return collection


def create_textured_material(name: str, texture_path: Path, alpha: bool = False, emission: bool = False) -> bpy.types.Material:
    material = bpy.data.materials.new(name)
    material.use_nodes = True
    material.diffuse_color = (1.0, 1.0, 1.0, 0.65 if alpha else 1.0)
    material.blend_method = "BLEND" if alpha else "CLIP"
    material.use_screen_refraction = alpha

    nodes = material.node_tree.nodes
    bsdf = nodes.get("Principled BSDF")
    if bsdf is None:
        return material

    texture = nodes.new(type="ShaderNodeTexImage")
    texture.image = bpy.data.images.load(str(texture_path))
    texture.interpolation = "Closest"
    material.node_tree.links.new(texture.outputs["Color"], bsdf.inputs["Base Color"])
    if "Alpha" in bsdf.inputs:
        material.node_tree.links.new(texture.outputs["Alpha"], bsdf.inputs["Alpha"])
    if emission:
        if "Emission Color" in bsdf.inputs:
            material.node_tree.links.new(texture.outputs["Color"], bsdf.inputs["Emission Color"])
        if "Emission Strength" in bsdf.inputs:
            bsdf.inputs["Emission Strength"].default_value = 1.8
    return material


def create_flat_material(name: str, color: tuple[float, float, float, float], emission: bool = False) -> bpy.types.Material:
    material = bpy.data.materials.new(name)
    material.diffuse_color = color
    material.use_nodes = True
    bsdf = material.node_tree.nodes.get("Principled BSDF")
    if bsdf is not None:
        bsdf.inputs["Base Color"].default_value = color
        if "Alpha" in bsdf.inputs:
            bsdf.inputs["Alpha"].default_value = color[3]
        if emission:
            if "Emission Color" in bsdf.inputs:
                bsdf.inputs["Emission Color"].default_value = color
            if "Emission Strength" in bsdf.inputs:
                bsdf.inputs["Emission Strength"].default_value = 1.6
    return material


def create_materials() -> dict[str, bpy.types.Material]:
    return {
        "base": create_textured_material("pg_base_texture", BASE_TEXTURE, alpha=False, emission=False),
        "glow": create_textured_material("pg_glow_texture", GLOW_TEXTURE, alpha=True, emission=True),
        "glass": create_textured_material("pg_glass_tube", GLOW_TEXTURE, alpha=True, emission=True),
        "core_tint": create_flat_material("portal_core_blue_preview", (0.2, 0.65, 1.0, 1.0), emission=True),
    }


def local_cube_vertices(part: ModelPart) -> list[Vector]:
    x0, y0, z0 = part.x, part.y, part.z
    x1, y1, z1 = x0 + part.dx, y0 + part.dy, z0 + part.dz
    return [
        Vector((x0, y0, z0)),
        Vector((x1, y0, z0)),
        Vector((x1, y1, z0)),
        Vector((x0, y1, z0)),
        Vector((x0, y0, z1)),
        Vector((x1, y0, z1)),
        Vector((x1, y1, z1)),
        Vector((x0, y1, z1)),
    ]


FACE_DEFINITIONS = [
    ("north", [0, 1, 2, 3]),
    ("south", [5, 4, 7, 6]),
    ("west", [4, 0, 3, 7]),
    ("east", [1, 5, 6, 2]),
    ("up", [4, 5, 1, 0]),
    ("down", [3, 2, 6, 7]),
]


def material_key_for(part_name: str) -> str:
    if part_name in {"core", "indicator"}:
        return "glow"
    if part_name in {"tube1", "tube2", "tube8"}:
        return "glass"
    return "base"


def make_cube_object(
    part: ModelPart,
    world_matrix: Matrix,
    suffix: str,
    material: bpy.types.Material,
    collection: bpy.types.Collection,
) -> bpy.types.Object:
    local_vertices = local_cube_vertices(part)
    transformed = [mc_to_blender(world_matrix @ vertex.to_4d().to_3d()) for vertex in local_vertices]
    faces = [indices for _, indices in FACE_DEFINITIONS]
    mesh = bpy.data.meshes.new(f"{part.name}{suffix}_mesh")
    mesh.from_pydata(transformed, [], faces)
    mesh.materials.append(material)

    uv_layer = mesh.uv_layers.new(name="UVMap")
    face_uvs = cube_face_uvs(part)
    for polygon, (face_name, _) in zip(mesh.polygons, FACE_DEFINITIONS):
        for loop_index, uv in zip(polygon.loop_indices, face_uvs[face_name]):
            uv_layer.data[loop_index].uv = uv

    mesh.update(calc_edges=True)
    obj = bpy.data.objects.new(f"{part.name}{suffix}", mesh)
    collection.objects.link(obj)
    return obj


def descendant_names(parent_var: str, by_parent: dict[str, list[ModelPart]]) -> set[str]:
    names = set()
    for child in by_parent.get(parent_var, []):
        names.add(child.var_name)
        names.update(descendant_names(child.var_name, by_parent))
    return names


def create_part_recursive(
    part: ModelPart,
    inherited_matrix: Matrix,
    by_parent: dict[str, list[ModelPart]],
    suffix: str,
    materials: dict[str, bpy.types.Material],
    collection: bpy.types.Collection,
    skip_vars: set[str],
    extra_matrix: Matrix | None = None,
) -> None:
    if part.var_name in skip_vars:
        return

    part_matrix = inherited_matrix @ mc_pose_matrix(part)
    object_matrix = part_matrix if extra_matrix is None else extra_matrix @ part_matrix
    make_cube_object(part, object_matrix, suffix, materials[material_key_for(part.name)], collection)

    for child in by_parent.get(part.var_name, []):
        create_part_recursive(child, part_matrix, by_parent, suffix, materials, collection, skip_vars, extra_matrix)


def claw_extra_matrix(degrees: float) -> Matrix:
    pivot_y = 0.96875 * 16.0
    return (
        Matrix.Translation(Vector((0.0, pivot_y, 0.0)))
        @ Matrix.Rotation(math.radians(degrees), 4, "X")
        @ Matrix.Translation(Vector((0.0, -pivot_y, 0.0)))
    )


def add_scaled_duplicate(
    parts_by_var: dict[str, ModelPart],
    parent_matrices: dict[str, Matrix],
    part_var: str,
    center: tuple[float, float, float],
    scale: tuple[float, float, float],
    suffix: str,
    material: bpy.types.Material,
    collection: bpy.types.Collection,
) -> None:
    part = parts_by_var[part_var]
    transform = (
        Matrix.Translation(Vector(center))
        @ Matrix.Diagonal((scale[0], scale[1], scale[2], 1.0))
        @ Matrix.Translation(Vector((-center[0], -center[1], -center[2])))
    )
    make_cube_object(part, transform @ parent_matrices[part_var], suffix, material, collection)


def build_scene(parts: list[ModelPart]) -> None:
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete()

    materials = create_materials()
    base_collection = ensure_collection("Portal Gun Base")
    barrel_collection = ensure_collection("Portal Gun Barrel")
    claw_collection = ensure_collection("Portal Gun Claws")
    glow_collection = ensure_collection("Portal Gun Glow")

    by_parent: dict[str, list[ModelPart]] = {}
    parts_by_var = {part.var_name: part for part in parts}
    for part in parts:
        by_parent.setdefault(part.parent_var, []).append(part)

    claw_hierarchy = descendant_names("claw1A", by_parent) | {"claw1A"}
    # edgeF is intentionally disabled in the current renderer because it produced a rogue rectangle.
    base_skip_vars = claw_hierarchy | {"edgeF", "core", "indicator", "tube1", "tube2", "tube8"}

    parent_matrices: dict[str, Matrix] = {}

    def collect_matrices(parent_var: str, parent_matrix: Matrix) -> None:
        for child in by_parent.get(parent_var, []):
            matrix = parent_matrix @ mc_pose_matrix(child)
            parent_matrices[child.var_name] = matrix
            collect_matrices(child.var_name, matrix)

    collect_matrices("root", Matrix.Identity(4))

    for part in by_parent.get("root", []):
        collection = barrel_collection if part.name.startswith(("edge", "muzzle", "frontShell", "tube", "innerBlock", "claw")) else base_collection
        create_part_recursive(part, Matrix.Identity(4), by_parent, "", materials, collection, base_skip_vars)

    claw_root = parts_by_var["claw1A"]
    claw_variants = [
        ("_top_claw", Matrix.Identity(4)),
        ("_right_claw", claw_extra_matrix(135.0)),
        ("_left_claw", claw_extra_matrix(-135.0)),
    ]
    for suffix, extra in claw_variants:
        create_part_recursive(claw_root, Matrix.Identity(4), by_parent, suffix, materials, claw_collection, set(), extra)

    add_scaled_duplicate(parts_by_var, parent_matrices, "core", (11.0, 14.0, 0.0), (0.99, 0.7, 0.7), "_inner_glow", materials["glow"], glow_collection)
    make_cube_object(parts_by_var["core"], parent_matrices["core"], "_outer_glow", materials["glow"], glow_collection)
    add_scaled_duplicate(parts_by_var, parent_matrices, "indicator", (-10.84, 6.35, 0.0), (0.8, 0.99, 0.8), "_inner_glow", materials["glow"], glow_collection)
    make_cube_object(parts_by_var["indicator"], parent_matrices["indicator"], "_outer_glow", materials["glow"], glow_collection)
    for tube_var in ("tube1", "tube2", "tube8"):
        make_cube_object(parts_by_var[tube_var], parent_matrices[tube_var], "_glass", materials["glass"], glow_collection)

    add_camera_and_light()
    annotate_scene()


def add_camera_and_light() -> None:
    center, size = scene_bounds()
    max_size = max(size.x, size.y, size.z)

    bpy.ops.object.light_add(type="AREA", location=center + Vector((-1.8, -3.0, 3.0)))
    light = bpy.context.object
    light.name = "Preview Area Light"
    light.data.energy = 450
    light.data.size = 4.0

    camera_location = center + Vector((max_size * 0.7, -max_size * 1.65, max_size * 0.9))
    bpy.ops.object.camera_add(location=camera_location)
    camera = bpy.context.object
    camera.name = "Preview Camera"
    camera.data.lens = 35
    look_at(camera, center)
    bpy.context.scene.camera = camera

    available_engines = {item.identifier for item in bpy.context.scene.render.bl_rna.properties["engine"].enum_items}
    bpy.context.scene.render.engine = "BLENDER_EEVEE_NEXT" if "BLENDER_EEVEE_NEXT" in available_engines else "BLENDER_EEVEE"
    if hasattr(bpy.context.scene, "eevee"):
        bpy.context.scene.eevee.taa_render_samples = 64
    bpy.context.scene.view_settings.view_transform = "Filmic"
    bpy.context.scene.view_settings.look = "Medium High Contrast"
    bpy.context.scene.unit_settings.system = "METRIC"
    bpy.context.scene.unit_settings.scale_length = 1.0


def scene_bounds() -> tuple[Vector, Vector]:
    mesh_objects = [obj for obj in bpy.data.objects if obj.type == "MESH"]
    if not mesh_objects:
        return Vector((0.0, 0.0, 0.0)), Vector((1.0, 1.0, 1.0))

    min_corner = Vector((float("inf"), float("inf"), float("inf")))
    max_corner = Vector((float("-inf"), float("-inf"), float("-inf")))
    for obj in mesh_objects:
        for corner in obj.bound_box:
            world = obj.matrix_world @ Vector(corner)
            min_corner.x = min(min_corner.x, world.x)
            min_corner.y = min(min_corner.y, world.y)
            min_corner.z = min(min_corner.z, world.z)
            max_corner.x = max(max_corner.x, world.x)
            max_corner.y = max(max_corner.y, world.y)
            max_corner.z = max(max_corner.z, world.z)
    return (min_corner + max_corner) * 0.5, max_corner - min_corner


def look_at(obj: bpy.types.Object, target: Vector) -> None:
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def annotate_scene() -> None:
    bpy.context.scene["source_model"] = str(MODEL_SOURCE.relative_to(REPO_ROOT))
    bpy.context.scene["source_base_texture"] = str(BASE_TEXTURE.relative_to(REPO_ROOT))
    bpy.context.scene["source_glow_texture"] = str(GLOW_TEXTURE.relative_to(REPO_ROOT))
    bpy.context.scene["export_note"] = "Reconstructed from PortalGunModel.java cuboids; not an original artist source file."


def main() -> None:
    args = parse_args()
    output = Path(args.output).resolve()
    output.parent.mkdir(parents=True, exist_ok=True)
    parts = parse_model_parts()
    build_scene(parts)
    bpy.ops.wm.save_as_mainfile(filepath=str(output))
    print(f"Exported {len(parts)} PortalGunModel parts to {output}")


if __name__ == "__main__":
    main()
