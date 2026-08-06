"""Ejecutar (con Blender 5.2+) desde blender/scripts/:

    blender --background --python blender_pipeline_photo.py

Toma los .obj/.mtl generados por generate_photo_relief.py, los importa uno
por uno, sube la rugosidad del material para que domine la foto en vez del
brillo por defecto, y exporta cada uno a .glb dentro de
app/src/main/assets/models/. También guarda un .blend editable por figura en
blender/models/ (no se versiona, ver .gitignore) por si se quiere retocar
algo directamente en Blender.
"""
import bpy
import os

SCRIPTS_DIR = os.path.dirname(os.path.abspath(__file__))
BLENDER_DIR = os.path.normpath(os.path.join(SCRIPTS_DIR, ".."))
REPO_ROOT = os.path.normpath(os.path.join(BLENDER_DIR, ".."))

OBJ_DIR = os.path.join(SCRIPTS_DIR, "obj_models_photo")
BLEND_OUT_DIR = os.path.join(BLENDER_DIR, "models")
GLB_OUT_DIR = os.path.join(REPO_ROOT, "app", "src", "main", "assets", "models")

FIGURES = ["estela_gobernante", "cabeza_kinich_ahau", "altar_zoomorfo", "escriba_sedente"]

os.makedirs(BLEND_OUT_DIR, exist_ok=True)
os.makedirs(GLB_OUT_DIR, exist_ok=True)

for name in FIGURES:
    bpy.ops.wm.read_factory_settings(use_empty=True)

    obj_path = os.path.join(OBJ_DIR, f"{name}.obj")
    bpy.ops.wm.obj_import(filepath=obj_path)

    imported = bpy.context.selected_objects[0]
    imported.name = name

    # Sube la rugosidad para que la foto domine el aspecto en vez del brillo
    # por defecto del material. Solo toca Roughness/Specular (glTF core) --
    # dejar Specular en el valor por defecto (0.5) evita que el exportador
    # agregue la extension KHR_materials_specular, que three.js r128 (usado
    # en la vitrina web) no soporta.
    for slot in imported.material_slots:
        mat = slot.material
        if mat and mat.use_nodes:
            bsdf = mat.node_tree.nodes.get("Principled BSDF")
            if bsdf:
                bsdf.inputs["Roughness"].default_value = 0.85
                for key in ("Specular IOR Level", "Specular"):
                    if key in bsdf.inputs:
                        bsdf.inputs[key].default_value = 0.5

    blend_path = os.path.join(BLEND_OUT_DIR, f"{name}.blend")
    bpy.ops.wm.save_as_mainfile(filepath=blend_path)

    glb_path = os.path.join(GLB_OUT_DIR, f"{name}.glb")
    bpy.ops.export_scene.gltf(filepath=glb_path, export_format="GLB")

    print("OK:", name, "->", blend_path, "y", glb_path)
