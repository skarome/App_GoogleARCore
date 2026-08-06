"""Genera, para cada figura, un plano en "relieve" (con un leve abultamiento
al centro y algo de grosor en los bordes) texturizado con la foto real de la
pieza, en vez de una forma geometrica generica. Funciona bien para estelas y
altares mayas porque son objetos tallados casi planos por naturaleza.

Salida: .obj + .mtl (con map_Kd apuntando a la foto) en obj_models_photo/,
listos para que blender_pipeline_photo.py los exporte a .glb.
"""
import math
import os
import shutil

BASE = os.path.dirname(os.path.abspath(__file__))
PHOTOS_DIR = os.path.normpath(os.path.join(BASE, "..", "real_photos"))
OUT_DIR = os.path.join(BASE, "obj_models_photo")
os.makedirs(OUT_DIR, exist_ok=True)


def get_jpeg_size(path):
    """Lee el ancho/alto de un JPEG leyendo sus marcadores SOF, sin depender
    de Pillow/numpy."""
    with open(path, "rb") as f:
        data = f.read()
    i = 2
    while i < len(data):
        if data[i] != 0xFF:
            i += 1
            continue
        marker = data[i + 1]
        if marker in (0xC0, 0xC1, 0xC2, 0xC3):
            height = (data[i + 5] << 8) + data[i + 6]
            width = (data[i + 7] << 8) + data[i + 8]
            return width, height
        seg_len = (data[i + 2] << 8) + data[i + 3]
        i += 2 + seg_len
    raise ValueError("No se encontro el marcador SOF en " + path)


class Mesh:
    def __init__(self):
        self.v, self.vt, self.n, self.f = [], [], [], []

    def add_quad(self, p0, p1, p2, p3, uv0, uv1, uv2, uv3):
        ax = p1[0] - p0[0]; ay = p1[1] - p0[1]; az = p1[2] - p0[2]
        bx = p2[0] - p0[0]; by = p2[1] - p0[1]; bz = p2[2] - p0[2]
        nx = ay * bz - az * by
        ny = az * bx - ax * bz
        nz = ax * by - ay * bx
        length = math.sqrt(nx * nx + ny * ny + nz * nz) or 1.0
        n = (nx / length, ny / length, nz / length)
        base = len(self.v)
        for p, uv in zip((p0, p1, p2, p3), (uv0, uv1, uv2, uv3)):
            self.v.append(p)
            self.vt.append(uv)
            self.n.append(n)
        self.f.append((base + 1, base + 2, base + 3))
        self.f.append((base + 1, base + 3, base + 4))


def build_relief(width, height, thickness=0.09, bulge=0.05, cols=18, rows=22):
    """Plano vertical (XY) con la cara frontal ligeramente abultada hacia +Z
    (relieve) y una cara trasera plana a -thickness, con paredes laterales
    para que se vea como un bloque solido, no una hoja de papel."""
    m = Mesh()
    hx = width / 2.0

    def front_point(col, row):
        u = col / (cols - 1)
        v = row / (rows - 1)
        x = -hx + u * width
        y = v * height
        # Perfil de abultamiento tipo domo suave (mayor al centro).
        bx = math.sin(u * math.pi)
        by = math.sin(v * math.pi)
        z = bulge * bx * by
        return (x, y, z), (u, v)

    # Cara frontal (con foto).
    grid = [[front_point(c, r) for c in range(cols)] for r in range(rows)]
    for r in range(rows - 1):
        for c in range(cols - 1):
            p00, uv00 = grid[r][c]
            p10, uv10 = grid[r][c + 1]
            p11, uv11 = grid[r + 1][c + 1]
            p01, uv01 = grid[r + 1][c]
            m.add_quad(p00, p10, p11, p01, uv00, uv10, uv11, uv01)

    # Cara trasera (plana, misma textura reutilizada -- no se ve casi nunca).
    back_z = -thickness
    corners_back = [
        (-hx, 0, back_z), (hx, 0, back_z), (hx, height, back_z), (-hx, height, back_z)
    ]
    m.add_quad(corners_back[0], corners_back[3], corners_back[2], corners_back[1],
               (0, 0), (0, 1), (1, 1), (1, 0))

    # Paredes laterales / base / tope, conectando el borde frontal (abultado)
    # con el borde trasero plano, para dar sensacion de grosor real.
    top_front = [grid[rows - 1][c][0] for c in range(cols)]
    bot_front = [grid[0][c][0] for c in range(cols)]
    left_front = [grid[r][0][0] for r in range(rows)]
    right_front = [grid[r][cols - 1][0] for r in range(rows)]

    def side_strip(front_pts):
        n = len(front_pts)
        for i in range(n - 1):
            fa, fb = front_pts[i], front_pts[i + 1]
            ba = (fa[0], fa[1], back_z)
            bb = (fb[0], fb[1], back_z)
            m.add_quad(fa, fb, bb, ba, (0, 0), (1, 0), (1, 1), (0, 1))

    side_strip(bot_front)
    side_strip(top_front)
    side_strip(left_front)
    side_strip(right_front)

    return m


def write_obj_mtl(name, mesh, texture_filename):
    obj_path = os.path.join(OUT_DIR, f"{name}.obj")
    mtl_path = os.path.join(OUT_DIR, f"{name}.mtl")

    with open(mtl_path, "w", encoding="utf-8") as f:
        f.write(f"newmtl {name}_material\n")
        f.write("Kd 1.0 1.0 1.0\nKa 0.0 0.0 0.0\nKs 0.03 0.03 0.03\nNs 6.0\nillum 2\n")
        f.write(f"map_Kd {texture_filename}\n")

    with open(obj_path, "w", encoding="utf-8") as out:
        out.write(f"mtllib {name}.mtl\no {name}\n")
        for v in mesh.v:
            out.write("v %.6f %.6f %.6f\n" % v)
        for vt in mesh.vt:
            out.write("vt %.6f %.6f\n" % vt)
        for vn in mesh.n:
            out.write("vn %.6f %.6f %.6f\n" % vn)
        out.write(f"usemtl {name}_material\n")
        for a, bb, c in mesh.f:
            out.write(f"f {a}/{a}/{a} {bb}/{bb}/{bb} {c}/{c}/{c}\n")


FIGURES = [
    ("estela_gobernante", "estela_copan_stela_b.jpg", 0.10, 0.045),
    ("cabeza_kinich_ahau", "cabeza_copan_stela_h_face.jpg", 0.09, 0.06),
    ("altar_zoomorfo", "altar_copan_altar_g2.jpg", 0.12, 0.05),
    ("escriba_sedente", "escriba_pauah_tun_copan.jpg", 0.10, 0.05),
]


def main():
    for name, photo, thickness, bulge in FIGURES:
        photo_path = os.path.join(PHOTOS_DIR, photo)
        w_px, h_px = get_jpeg_size(photo_path)
        aspect = w_px / h_px
        mesh = build_relief(width=aspect, height=1.0, thickness=thickness, bulge=bulge)
        write_obj_mtl(name, mesh, photo)
        shutil.copyfile(photo_path, os.path.join(OUT_DIR, photo))
        print(f"{name}: foto {w_px}x{h_px} (aspect {aspect:.3f}), verts={len(mesh.v)}")


if __name__ == "__main__":
    main()
