# Archivos .blend

No versiono los `.blend` de esta carpeta (ver `.gitignore`): son un
subproducto mecánico de importar los `.obj` de `generate_photo_relief.py` en
Blender antes de exportarlos a `.glb`, así que no aportan nada que el script
no pueda regenerar en segundos.

Para tenerlos localmente (por ejemplo, para retocar algo a mano en Blender):

```bash
cd blender/scripts
python3 generate_photo_relief.py
blender --background --python blender_pipeline_photo.py
```

Esto los deja aquí, uno por figura, y de paso sobrescribe los `.glb` en
`app/src/main/assets/models/`.
