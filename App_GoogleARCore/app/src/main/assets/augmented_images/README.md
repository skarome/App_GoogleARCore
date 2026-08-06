# Imágenes objetivo (Augmented Images)

Los `.jpg` de esta carpeta son **fotografías reales** de monumentos mayas
del sitio arqueológico de Copán, Honduras, tomadas de Wikimedia Commons con
licencia libre (tabla de créditos abajo). **No confirmé todavía** que sean
las mismas piezas exhibidas en el Museo Regional de Arqueología Maya de
Santa Rosa de Copán — la mayoría están en el sitio de Copán Ruinas o en su
Museo de Escultura, así que eso lo tengo pendiente de revisar directamente
con el museo antes de publicar.

| Archivo | Pieza | Fotógrafo | Licencia | Fuente |
|---|---|---|---|---|
| `target_estela_gobernante.jpg` | Estela B, Copán | Nosferattus | CC0 | [Wikimedia](https://commons.wikimedia.org/wiki/File:Cop%C3%A1n_Stela_B.jpg) |
| `target_cabeza_kinich_ahau.jpg` | Estela H (detalle), Copán | Infrogmation | CC BY-SA 4.0 | [Wikimedia](https://commons.wikimedia.org/wiki/File:CopanHFace.jpg) |
| `target_altar_zoomorfo.jpg` | Altar G2, Copán | Dennis G. Jarvis | CC BY-SA 2.0 | [Wikimedia](https://commons.wikimedia.org/wiki/File:Honduras-0281_-_Altar_G2_(2213597219).jpg) |
| `target_escriba_sedente.jpg` | Figura de Pauahtun, Estructura 9N-82, Copán | Stefan Krasowski | CC BY 2.0 | [Wikimedia](https://commons.wikimedia.org/wiki/File:Pauah_Tun_scribe_figure,_Cop%C3%A1n,_Honduras.jpg) |

Las licencias CC BY / CC BY-SA exigen dar crédito visible al fotógrafo, así
que ya lo muestro en la pantalla de detalle de cada figura
(`PantallaDetalleFigura.kt`, campo `creditoFoto` en
`RepositorioFigurasMaya.kt`). Si en algún momento cambio estas fotos por
otras, ese crédito hay que actualizarlo o quitarlo según corresponda.

Estas mismas fotos (reducidas) son también la textura de los modelos 3D en
`assets/models/` — ver `assets/models/README.md`.

## Pendiente: reemplazar por fotos tomadas en el museo real

1. Confirmar qué piezas exhibe realmente el Museo Regional de Arqueología
   Maya de Santa Rosa de Copán — puede que no coincidan con las 4 de aquí
   (que son del sitio de Copán Ruinas).
2. Fotografía nítida, bien iluminada y de frente de cada pieza (o de su
   cédula informativa), evitando reflejos y sombras fuertes.
3. Reemplazar el archivo correspondiente manteniendo el nombre que aparece
   en `RepositorioFigurasMaya.kt` (campo `archivoImagenReferencia`), o
   actualizar esa referencia si cambio de nombre/formato.
4. En `PantallaRa.kt`, ajustar el ancho físico en metros que se pasa a
   `baseDatos.addImage(...)` (actualmente `0.20f`) para que coincida con el
   tamaño real de la fotografía o cédula impresa.
5. Validar la calidad de tracking con la herramienta oficial `arcoreimg`:
   https://developers.google.com/ar/develop/augmented-images
