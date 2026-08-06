# Museo Maya RA · Copán

App Android con **Google ARCore** para mostrar en realidad aumentada
monumentos mayas de Copán, Honduras: apunto la cámara a una foto de la
pieza, aparece un modelo 3D anclado en el espacio (un relieve texturizado
con la foto real), lo puedo ver a **tamaño real** o **agrandado**, y
consultar su historia y ficha técnica.

## Estado del proyecto

Compila y corre. Probado con `gradle assembleDebug` (Kotlin 2.4.10, AGP
8.13.0, `arsceneview` 4.25.0 fijada a propósito — la 4.26 rediseñó la API de
forma incompatible) e instalado en un teléfono físico. El teléfono de
prueba (Realme RMX3511) no está en la lista de dispositivos certificados
por Google para ARCore, así que ahí no pude probar la parte de RA en sí —
sí las demás pantallas. Lista de dispositivos soportados:
https://developers.google.com/ar/devices

## Qué incluye

- **Inicio**: introducción a la civilización maya y la región de Copán.
- **Lista de figuras**: 4 monumentos reales de Copán (ver abajo).
- **Detalle por figura**: historia, ficha técnica (período, material,
  procedencia, altura real), crédito de la fotografía, y botón para verla
  en RA.
- **Pantalla de RA** (ARCore + [SceneView](https://github.com/SceneView/sceneview-android)):
  - Reconocimiento de imagen (*Augmented Images*) en tiempo real — apunto a
    la foto de la figura y ARCore la detecta.
  - Ancla el modelo 3D correspondiente sobre la imagen reconocida.
  - Botón para alternar entre **tamaño real** y **agrandado** (factor de
    escala configurable por figura).
  - Manejo de permiso de cámara integrado.

## Contenido: piezas reales, pendiente de confirmar con el museo

`RepositorioFigurasMaya.kt` tiene 4 monumentos reales y documentados del
sitio arqueológico de Copán: la Estela B, un detalle de la Estela H, el
Altar G2 y una figura de Pauahtun de la Estructura 9N-82. Las fotos son de
Wikimedia Commons con licencia libre (créditos en
`app/src/main/assets/augmented_images/README.md` y en la pantalla de
detalle de cada figura, como exigen las licencias CC BY / CC BY-SA).

Lo que todavía no confirmé: si estas son las mismas piezas que exhibe el
Museo Regional de Arqueología Maya de Santa Rosa de Copán — la mayoría
están en el sitio de Copán Ruinas o en su Museo de Escultura, a una hora de
ahí. Antes de publicar la app de verdad necesito revisar esto con el museo,
y lo mismo con los modelos 3D: son un "relieve fotográfico" (una foto con
volumen simulado, ver `app/src/main/assets/models/README.md`), no un
escaneo 3D fiel de la pieza.

## Cómo abrir y compilar

1. Abrir la carpeta del proyecto en Android Studio.
2. Dejar que sincronice Gradle y descargue las dependencias.
3. Ejecutar en un **dispositivo físico compatible con ARCore** (no funciona
   en emulador, y no todos los teléfonos están certificados — ver la lista
   de arriba).
4. La primera vez, Servicios de Google Play para RA se instala/actualiza
   solo (la app lo pide vía `meta-data com.google.ar.core "required"` en
   el manifest).

### Probar el reconocimiento de imagen sin ir al sitio arqueológico

Las fotos de `app/src/main/assets/augmented_images/*.jpg` funcionan como
imagen objetivo: las puedo imprimir o mostrar en la pantalla de otro
dispositivo (a buen tamaño, idealmente ~20 cm de ancho, que es el valor
configurado en `PantallaRa.kt`) y apuntar la cámara desde la pantalla de RA.

## Estructura del proyecto

```
app/src/main/java/hn/copan/mayaar/
├── ActividadPrincipal.kt          # NavHost + puerta de permiso de cámara
├── datos/
│   ├── FiguraMaya.kt               # Modelo de datos de una figura
│   └── RepositorioFigurasMaya.kt   # Las 4 figuras y su contenido
└── interfaz/
    ├── tema/                        # Paleta y tipografía Compose
    ├── componentes/                 # TarjetaFigura, IconoMarcador
    └── pantallas/
        ├── PantallaInicio.kt
        ├── PantallaListaFiguras.kt
        ├── PantallaDetalleFigura.kt
        └── PantallaRa.kt             # Pantalla ARCore + SceneView

blender/
├── real_photos/                  # Fotos fuente (Wikimedia Commons)
├── scripts/                      # Pipeline de generación de los .glb
└── models/                       # .blend regenerables (no versionados)
```

## Pendientes / próximos pasos

- Confirmar con el Museo Regional de Santa Rosa de Copán qué piezas exhibe
  realmente, y ajustar fotos/historia si no coinciden con las 4 actuales.
- Reemplazar el relieve fotográfico por un escaneo 3D real cuando haya
  acceso a fotogrametría de las piezas (`blender/README.md` tiene el
  pipeline).
- Ideas para más adelante: audio-guía narrada, modo "galería agrandada"
  para explorar todas las figuras desde casa, buscador, favoritos,
  multi-idioma (español/inglés), pantalla "sobre el museo", *Cloud
  Anchors* para experiencias compartidas entre varios visitantes.
