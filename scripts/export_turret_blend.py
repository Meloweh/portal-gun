#!/usr/bin/env python3
"""Export the current TurretModel cuboid mesh to a Blender file.

Run with:
  blender --background --python scripts/export_turret_blend.py -- --output models/sentry_turret.blend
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
MODEL_SOURCE = REPO_ROOT / "src/main/java/github/meloweh/portalgun/client/model/TurretModel.java"
TURRET_TEXTURE = REPO_ROOT / "src/main/resources/assets/portalgun/textures/entity/turret.png"
DEFECTIVE_TEXTURE = REPO_ROOT / "src/main/resources/assets/portalgun/textures/entity/turret_defective.png"
TEXTURE_WIDTH = 64.0
TEXTURE_HEIGHT = 32.0
MODEL_SCALE = 1.0 / 16.0


@dataclass(frozen=True)
class Cuboid:
    u: int
    v: int
    x: float
    y: float
    z: float
    dx: float
    dy: float
    dz: float
    mirror: bool


@dataclass(frozen=True)
class ModelPart:
    var_name: str
    name: str
    parent_var: str
    px: float
    py: float
    pz: float
    x_rot: float
    y_rot: float
    z_rot: float
    cuboids: tuple[Cuboid, ...]


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Export TurretModel.java to a Blender file.")
    parser.add_argument(
        "--output",
        default=str(REPO_ROOT / "models/sentry_turret.blend"),
        help="Output .blend file path.",
    )
    argv = sys.argv[sys.argv.index("--") + 1 :] if "--" in sys.argv else []
    return parser.parse_args(argv)


def strip_float_suffixes(value: str) -> str:
    return re.sub(r"(?<=\d)[FfDd]\b", "", value.strip())


def parse_float(value: str) -> float:
    expression = strip_float_suffixes(value).replace("Mth.PI", "math.pi")
    if not re.fullmatch(r"[0-9eE+\-*/(). mathpi]+", expression):
        raise ValueError(f"Unsupported numeric expression: {value}")
    return float(eval(expression, {"__builtins__": {}}, {"math": math}))


def split_top_level(arguments: str) -> list[str]:
    result: list[str] = []
    start = 0
    depth = 0
    for index, char in enumerate(arguments):
        if char == "(":
            depth += 1
        elif char == ")":
            depth -= 1
        elif char == "," and depth == 0:
            result.append(arguments[start:index].strip())
            start = index + 1
    result.append(arguments[start:].strip())
    return result


def matching_paren(source: str, open_index: int) -> int:
    depth = 0
    for index in range(open_index, len(source)):
        char = source[index]
        if char == "(":
            depth += 1
        elif char == ")":
            depth -= 1
            if depth == 0:
                return index
    raise ValueError(f"No matching ')' at {open_index}")


def previous_identifier(source: str, end_index: int) -> str:
    index = end_index - 1
    while index >= 0 and source[index].isspace():
        index -= 1
    end = index + 1
    while index >= 0 and (source[index].isalnum() or source[index] == "_"):
        index -= 1
    if end == index + 1:
        raise ValueError(f"No identifier before {end_index}")
    return source[index + 1:end]


def assignment_identifier(source: str, statement_start: int) -> str | None:
    statement = source[statement_start:]
    match = re.match(r"\s*PartDefinition\s+(\w+)\s*=", statement)
    return match.group(1) if match else None


def extract_create_body_layer_source() -> str:
    source = MODEL_SOURCE.read_text(encoding="utf-8")
    method_match = re.search(r"public\s+static\s+LayerDefinition\s+createBodyLayer\s*\(\)\s*\{", source)
    if method_match is None:
        raise ValueError(f"createBodyLayer() not found in {MODEL_SOURCE}")
    open_brace = source.find("{", method_match.start())
    depth = 0
    for index in range(open_brace, len(source)):
        if source[index] == "{":
            depth += 1
        elif source[index] == "}":
            depth -= 1
            if depth == 0:
                return source[open_brace + 1:index]
    raise ValueError("createBodyLayer() body is unterminated")


def parse_pose(expression: str) -> tuple[float, float, float, float, float, float]:
    expression = expression.strip()
    if expression == "PartPose.ZERO":
        return 0.0, 0.0, 0.0, 0.0, 0.0, 0.0
    if expression.startswith("PartPose.offsetAndRotation"):
        start = expression.index("(")
        end = matching_paren(expression, start)
        values = [parse_float(value) for value in split_top_level(expression[start + 1:end])]
        if len(values) != 6:
            raise ValueError(f"Expected 6 PartPose.offsetAndRotation values, got {len(values)}")
        return tuple(values)  # type: ignore[return-value]
    if expression.startswith("PartPose.offset"):
        start = expression.index("(")
        end = matching_paren(expression, start)
        values = [parse_float(value) for value in split_top_level(expression[start + 1:end])]
        if len(values) != 3:
            raise ValueError(f"Expected 3 PartPose.offset values, got {len(values)}")
        return values[0], values[1], values[2], 0.0, 0.0, 0.0
    raise ValueError(f"Unsupported PartPose expression: {expression}")


def parse_builder(builder: str) -> tuple[Cuboid, ...]:
    cuboids: list[Cuboid] = []
    mirror = False
    u = 0
    v = 0
    index = 0
    while index < len(builder):
        method_match = re.search(r"\.(mirror|texOffs|addBox)\s*\(", builder[index:])
        if method_match is None:
            break
        method = method_match.group(1)
        open_index = index + method_match.end() - 1
        close_index = matching_paren(builder, open_index)
        arguments = builder[open_index + 1:close_index].strip()

        if method == "mirror":
            if not arguments:
                mirror = True
            else:
                mirror = arguments.lower() == "true"
        elif method == "texOffs":
            values = split_top_level(arguments)
            if len(values) != 2:
                raise ValueError(f"Expected 2 texOffs values, got {len(values)}")
            u = int(parse_float(values[0]))
            v = int(parse_float(values[1]))
        elif method == "addBox":
            values = split_top_level(arguments)
            if len(values) < 6:
                raise ValueError(f"Expected at least 6 addBox values, got {len(values)}")
            x, y, z, dx, dy, dz = [parse_float(value) for value in values[:6]]
            cuboids.append(Cuboid(u, v, x, y, z, dx, dy, dz, mirror))

        index = close_index + 1
    return tuple(cuboids)


def parse_model_parts() -> list[ModelPart]:
    source = extract_create_body_layer_source()
    parts: list[ModelPart] = []
    generated_counts: dict[tuple[str, str], int] = {}
    index = 0
    while True:
        call_index = source.find(".addOrReplaceChild(", index)
        if call_index < 0:
            break

        parent_var = previous_identifier(source, call_index)
        open_index = source.find("(", call_index)
        close_index = matching_paren(source, open_index)
        statement_start = source.rfind(";", 0, call_index) + 1
        assigned_var = assignment_identifier(source, statement_start)

        arguments = split_top_level(source[open_index + 1:close_index])
        if len(arguments) != 3:
            raise ValueError(f"Expected 3 addOrReplaceChild arguments, got {len(arguments)}")
        name = arguments[0].strip().strip('"')
        builder = arguments[1]
        pose = parse_pose(arguments[2])
        if assigned_var is None:
            count_key = (parent_var, name)
            generated_counts[count_key] = generated_counts.get(count_key, 0) + 1
            assigned_var = f"{parent_var}_{name}_{generated_counts[count_key]}"
        parts.append(ModelPart(assigned_var, name, parent_var, *pose, parse_builder(builder)))
        index = close_index + 1

    if not parts:
        raise ValueError(f"No addOrReplaceChild definitions found in {MODEL_SOURCE}")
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


def cube_face_uvs(cuboid: Cuboid) -> dict[str, list[tuple[float, float]]]:
    u = float(cuboid.u)
    v = float(cuboid.v)
    dx = float(cuboid.dx)
    dy = float(cuboid.dy)
    dz = float(cuboid.dz)

    rects = {
        "west": (u, v + dz, u + dz, v + dz + dy),
        "east": (u + dz + dx, v + dz, u + dz + dx + dz, v + dz + dy),
        "up": (u + dz, v, u + dz + dx, v + dz),
        "down": (u + dz + dx, v, u + dz + dx + dx, v + dz),
        "north": (u + dz, v + dz, u + dz + dx, v + dz + dy),
        "south": (u + dz + dx + dz, v + dz, u + dz + dx + dz + dx, v + dz + dy),
    }

    face_uvs = {
        name: [
            uv_point(u0, v1),
            uv_point(u1, v1),
            uv_point(u1, v0),
            uv_point(u0, v0),
        ]
        for name, (u0, v0, u1, v1) in rects.items()
    }
    if cuboid.mirror:
        face_uvs = {
            name: [uvs[1], uvs[0], uvs[3], uvs[2]]
            for name, uvs in face_uvs.items()
        }
    return face_uvs


def ensure_collection(name: str) -> bpy.types.Collection:
    collection = bpy.data.collections.get(name)
    if collection is None:
        collection = bpy.data.collections.new(name)
        bpy.context.scene.collection.children.link(collection)
    return collection


def create_textured_material(name: str, texture_path: Path, emission: bool = False) -> bpy.types.Material:
    material = bpy.data.materials.new(name)
    material.use_nodes = True
    material.diffuse_color = (1.0, 1.0, 1.0, 1.0)
    material.blend_method = "CLIP"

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


def create_materials() -> dict[str, bpy.types.Material]:
    return {
        "turret": create_textured_material("turret_texture", TURRET_TEXTURE, emission=False),
        "turret_eye_glow": create_textured_material("turret_eye_glow", TURRET_TEXTURE, emission=True),
        "turret_defective_reference": create_textured_material("turret_defective_reference", DEFECTIVE_TEXTURE, emission=False),
    }


def local_cube_vertices(cuboid: Cuboid) -> list[Vector]:
    x0, y0, z0 = cuboid.x, cuboid.y, cuboid.z
    x1, y1, z1 = x0 + cuboid.dx, y0 + cuboid.dy, z0 + cuboid.dz
    if cuboid.mirror:
        x0, x1 = x1, x0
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


def collection_for(part: ModelPart, collections: dict[str, bpy.types.Collection]) -> bpy.types.Collection:
    if part.name == "eye":
        return collections["eye"]
    if "leg" in part.name:
        return collections["legs"]
    if part.parent_var in {"aiming", "rightArm", "leftArm"} or part.name in {"aiming", "right_arm", "left_arm", "right_support", "left_support"}:
        return collections["aiming"]
    return collections["body"]


def make_cube_object(
    part: ModelPart,
    cuboid: Cuboid,
    box_index: int,
    world_matrix: Matrix,
    material: bpy.types.Material,
    collection: bpy.types.Collection,
) -> bpy.types.Object:
    local_vertices = local_cube_vertices(cuboid)
    transformed = [mc_to_blender(world_matrix @ vertex.to_4d().to_3d()) for vertex in local_vertices]
    faces = [indices for _, indices in FACE_DEFINITIONS]
    suffix = "" if box_index == 0 else f"_box{box_index + 1}"
    mesh = bpy.data.meshes.new(f"{part.var_name}_{part.name}{suffix}_mesh")
    mesh.from_pydata(transformed, [], faces)
    mesh.materials.append(material)

    uv_layer = mesh.uv_layers.new(name="UVMap")
    face_uvs = cube_face_uvs(cuboid)
    for polygon, (face_name, _) in zip(mesh.polygons, FACE_DEFINITIONS):
        for loop_index, uv in zip(polygon.loop_indices, face_uvs[face_name]):
            uv_layer.data[loop_index].uv = uv

    mesh.update(calc_edges=True)
    obj = bpy.data.objects.new(f"{part.var_name}_{part.name}{suffix}", mesh)
    collection.objects.link(obj)
    return obj


def build_scene(parts: list[ModelPart]) -> None:
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete()

    materials = create_materials()
    collections = {
        "body": ensure_collection("Sentry Turret Body"),
        "aiming": ensure_collection("Sentry Turret Aiming Assembly"),
        "legs": ensure_collection("Sentry Turret Legs"),
        "eye": ensure_collection("Sentry Turret Eye Glow"),
    }

    by_parent: dict[str, list[ModelPart]] = {}
    for part in parts:
        by_parent.setdefault(part.parent_var, []).append(part)

    def create_part_recursive(part: ModelPart, parent_matrix: Matrix) -> None:
        part_matrix = parent_matrix @ mc_pose_matrix(part)
        collection = collection_for(part, collections)
        material = materials["turret_eye_glow"] if part.name == "eye" else materials["turret"]
        for index, cuboid in enumerate(part.cuboids):
            make_cube_object(part, cuboid, index, part_matrix, material, collection)
        for child in by_parent.get(part.var_name, []):
            create_part_recursive(child, part_matrix)

    for root_child in by_parent.get("root", []):
        create_part_recursive(root_child, Matrix.Identity(4))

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
    bpy.context.scene["source_texture"] = str(TURRET_TEXTURE.relative_to(REPO_ROOT))
    bpy.context.scene["source_defective_texture"] = str(DEFECTIVE_TEXTURE.relative_to(REPO_ROOT))
    bpy.context.scene["export_note"] = "Reconstructed from TurretModel.java cuboids; not an original artist source file."


def main() -> None:
    args = parse_args()
    output = Path(args.output).resolve()
    output.parent.mkdir(parents=True, exist_ok=True)
    parts = parse_model_parts()
    build_scene(parts)
    bpy.ops.wm.save_as_mainfile(filepath=str(output))
    cuboid_count = sum(len(part.cuboids) for part in parts)
    print(f"Exported {len(parts)} TurretModel parts / {cuboid_count} cuboids to {output}")


if __name__ == "__main__":
    main()
