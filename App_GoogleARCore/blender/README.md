# Generación de los modelos 3D

Los 4 modelos de `app/src/main/assets/models/` son planos en relieve (leve
abultamiento + algo de grosor en los bordes) texturizados con la fotografía
real de cada monumento, en vez de una forma inventada — funciona bien porque
las estelas y altares mayas son, en la práctica, tallas casi planas. El
porqué de este enfoque está en `app/src/main/assets/models/README.md`, y los
créditos/licencias de cada foto en
`app/src/main/assets/augmented_images/README.md`.

Las fotos fuente (ya redimensionadas a ~900px) están en `blender/real_photos/`.
Pipeline de generación:

```bash
cd blender/scripts
python3 generate_photo_relief.py                              # arma .obj/.mtl en obj_models_photo/
blender --background --python blender_pipeline_photo.py       # exporta .glb y guarda .blend
```

Sobrescribe los `.glb` en `app/src/main/assets/models/` y deja un `.blend`
editable por figura en `blender/models/` (no versionado — ver
`blender/models/README.md`).

Cada objeto queda a 1 unidad = 1 metro de altura, con la base apoyada en el
origen, porque `PantallaRa.kt` escala el nodo con `alturaRealMetros` en
runtime.

## Pendiente: reemplazar por un escaneo 3D real

El relieve fotográfico es un atajo — da sensación de volumen a partir de una
sola foto, pero no es un modelo 3D fiel. Además, las 4 piezas actuales son
del sitio de Copán Ruinas / su Museo de Escultura, sin confirmar todavía si
coinciden con lo que exhibe el Museo Regional de Santa Rosa de Copán — eso
lo tengo que revisar directamente con el museo antes de publicar. Para
llegar al resultado real:

1. Fotogrametría o escaneo 3D de la pieza real (si el museo lo permite) →
   importar en Blender, ajustar escala y pivote en la base, exportar a
   `.glb`.
2. `File > Export > glTF 2.0 (.glb/.gltf)`, formato **glTF Binary (.glb)**.
3. Sobrescribir el archivo correspondiente en `app/src/main/assets/models/`
   (mismo nombre que el campo `archivoModelo` en `RepositorioFigurasMaya.kt`).
4. Reemplazar también la imagen objetivo en
   `app/src/main/assets/augmented_images/` por la foto real de la pieza (o
   de su cédula del museo).
5. Actualizar `RepositorioFigurasMaya.kt` (nombre, historia, `creditoFoto`,
   `licenciaFoto`, `urlFuenteFoto`) con los datos correctos.
6. Recompilar en Android Studio.
