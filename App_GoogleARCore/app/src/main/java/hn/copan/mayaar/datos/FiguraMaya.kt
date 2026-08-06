package hn.copan.mayaar.datos

/**
 * Ficha de una figura maya exhibida en el museo.
 *
 * [archivoImagenReferencia] es el nombre del archivo dentro de
 * `app/src/main/assets/augmented_images/` que ARCore usará como imagen objetivo
 * (Augmented Images) para reconocer la foto real de la pieza.
 *
 * [archivoModelo] es el nombre del archivo .glb dentro de `app/src/main/assets/models/`:
 * un plano en relieve (no un escaneo 3D) texturizado con la misma foto real,
 * pensado para "dar volumen" a una foto plana en vez de mostrar una forma
 * geométrica genérica. Ver `blender/README.md`.
 *
 * [creditoFoto] y [licenciaFoto] identifican al autor y la licencia de la
 * fotografía real usada (de Wikimedia Commons) — varias son CC BY / CC BY-SA,
 * que exigen dar crédito visible al fotógrafo (se muestra en la ficha).
 */
data class FiguraMaya(
    val id: String,
    val nombre: String,
    val descripcionCorta: String,
    val periodo: String,
    val material: String,
    val sitioOrigen: String,
    val alturaRealMetros: Float,
    val factorEscalaAgrandado: Float,
    val historia: String,
    val archivoImagenReferencia: String,
    val archivoModelo: String,
    val colorMarcadorHex: String,
    val formaMarcador: FormaMarcador,
    val creditoFoto: String,
    val licenciaFoto: String,
    val urlFuenteFoto: String
)

enum class FormaMarcador { ESTELA, CABEZA, ALTAR, FIGURA_SENTADA }
