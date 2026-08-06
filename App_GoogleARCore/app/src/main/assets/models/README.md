# Modelos 3D (.glb)

Los 4 `.glb` de esta carpeta son **planos en relieve** (no un escaneo 3D
real): una malla con un leve abultamiento al centro y algo de grosor en los
bordes, texturizada con la **fotografía real** de cada monumento (ver
`assets/augmented_images/README.md` para créditos y licencias — son las
mismas fotos que uso como imagen de reconocimiento).

La idea es darle volumen a una foto plana en vez de mostrar una forma
geométrica genérica sin relación con la pieza real — funciona
particularmente bien porque estelas y altares mayas son, en la práctica,
tallas en relieve casi planas. Generados con
`blender/scripts/generate_photo_relief.py` (ver `blender/README.md`).

Cada modelo queda autoría a **1.0 unidad de altura = 1 metro**, con la base
apoyada en `y = 0` y el ancho proporcional al aspect ratio real de la foto.
La app escala el nodo en runtime usando `alturaRealMetros` (y
`alturaRealMetros * factorEscalaAgrandado` para el modo agrandado) de
`FiguraMaya`, así que cualquier `.glb` nuevo tiene que seguir esa misma
convención, o si no hay que ajustar `PantallaRa.kt`.

## Pendiente: reemplazar por un escaneo 3D real

El relieve fotográfico es un atajo, no un sustituto de un modelo 3D fiel.
Para el resultado real:

1. Fotogrametría de la pieza real (una app como Polycam / KIRI Engine / Luma
   AI, con 30-100 fotos alrededor de la pieza) o modelado manual.
2. Exportar en formato **glTF binario (.glb)**, optimizado (Draco o texturas
   comprimidas) para que cargue rápido en el celular.
3. Reemplazar el archivo correspondiente manteniendo el mismo nombre que
   aparece en `RepositorioFigurasMaya.kt` (campo `archivoModelo`), o
   actualizar esa referencia si uso otro nombre.
4. Revisar que la escala y el punto de apoyo (pivote) del modelo exportado
   coincidan con la convención de arriba.
