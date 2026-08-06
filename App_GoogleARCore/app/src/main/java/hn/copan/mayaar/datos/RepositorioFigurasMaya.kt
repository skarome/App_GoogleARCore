package hn.copan.mayaar.datos

/**
 * Contenido basado en monumentos reales y documentados del sitio arqueológico
 * de Copán, Honduras (a ~1 hora de Santa Rosa de Copán). Los datos históricos
 * (gobernante, fecha, estructura de origen) están verificados contra fuentes
 * arqueológicas públicas.
 *
 * Pendiente: aunque las piezas son reales, todavía no confirmé que sean las
 * mismas que exhibe el Museo Regional de Arqueología Maya de Santa Rosa de
 * Copán — la mayoría están en el sitio arqueológico de Copán Ruinas o en su
 * Museo de Escultura, así que eso lo tengo que revisar directamente con el
 * museo antes de publicar.
 *
 * Las fotografías son de Wikimedia Commons con licencia libre. Varias son
 * CC BY / CC BY-SA y exigen crédito al fotógrafo, por eso [FiguraMaya.creditoFoto]
 * se muestra en la UI.
 */
object RepositorioFigurasMaya {

    val figuras: List<FiguraMaya> = listOf(
        FiguraMaya(
            id = "estela_gobernante",
            nombre = "Estela B",
            descripcionCorta = "Monumento que retrata al gobernante Waxaklajuun Ubʼaah Kʼawiil, con las enigmáticas \"cabezas de guacamaya\" en las esquinas superiores.",
            periodo = "Período Clásico Maya — dedicada en 736 d.C.",
            material = "Toba volcánica tallada en alto relieve",
            sitioOrigen = "Gran Plaza de Copán, Honduras",
            alturaRealMetros = 2.6f,
            factorEscalaAgrandado = 3f,
            historia = "La Estela B forma parte de la serie de monumentos que el " +
                "decimotercer gobernante de Copán, Waxaklajuun Ubʼaah Kʼawiil " +
                "(\"18 Conejo\", que reinó de 695 a 738 d.C.), mandó tallar en la " +
                "Gran Plaza. Fue terminada en 736 d.C., hacia el final de su " +
                "reinado, en un momento de gran esplendor artístico: este " +
                "gobernante introdujo la escultura de bulto (en vez de solo " +
                "relieve plano), mostrándose con atavíos ceremoniales completos. " +
                "En esta estela sostiene la barra ceremonial de la serpiente " +
                "bicéfala, símbolo de autoridad divina, y su rostro emerge de " +
                "las fauces del \"Monstruo Montaña Guacamaya\". Lo más comentado " +
                "del monumento son las dos cabezas talladas en las esquinas " +
                "superiores: durante mucho tiempo se interpretaron como " +
                "elefantes —un misterio, ya que no existían elefantes en " +
                "América— pero los especialistas coinciden hoy en que " +
                "representan guacamayas estilizadas vistas de perfil.",
            archivoImagenReferencia = "target_estela_gobernante.jpg",
            archivoModelo = "estela_gobernante.glb",
            colorMarcadorHex = "#8C6A45",
            formaMarcador = FormaMarcador.ESTELA,
            creditoFoto = "Nosferattus",
            licenciaFoto = "CC0 1.0 (dominio público)",
            urlFuenteFoto = "https://commons.wikimedia.org/wiki/File:Cop%C3%A1n_Stela_B.jpg"
        ),
        FiguraMaya(
            id = "cabeza_kinich_ahau",
            nombre = "Estela H — detalle del rostro",
            descripcionCorta = "Rostro tallado del gobernante 18 Conejo, con un elaborado tocado ceremonial.",
            periodo = "Período Clásico Maya — dedicada en 730 d.C.",
            material = "Piedra caliza tallada, originalmente estucada y pintada",
            sitioOrigen = "Gran Plaza de Copán, Honduras",
            alturaRealMetros = 0.5f,
            factorEscalaAgrandado = 4f,
            historia = "Este detalle corresponde al rostro de la Estela H, otro de " +
                "los grandes monumentos que Waxaklajuun Ubʼaah Kʼawiil (18 " +
                "Conejo) dedicó en la Gran Plaza de Copán, en el año 730 d.C. " +
                "A diferencia de otras estelas del sitio, la H representa al " +
                "gobernante con rasgos y atuendo que algunos investigadores " +
                "asocian con una figura femenina o con la diosa lunar, lo que " +
                "ha generado debate académico sobre su significado exacto. " +
                "El rostro conserva el estilo naturalista y el altísimo nivel " +
                "de detalle escultórico por el que Copán es reconocido dentro " +
                "del mundo maya: cada monumento combinaba retrato, atavío " +
                "simbólico y textos jeroglíficos en una sola composición.",
            archivoImagenReferencia = "target_cabeza_kinich_ahau.jpg",
            archivoModelo = "cabeza_kinich_ahau.glb",
            colorMarcadorHex = "#B5442E",
            formaMarcador = FormaMarcador.CABEZA,
            creditoFoto = "Infrogmation",
            licenciaFoto = "CC BY-SA 4.0",
            urlFuenteFoto = "https://commons.wikimedia.org/wiki/File:CopanHFace.jpg"
        ),
        FiguraMaya(
            id = "altar_zoomorfo",
            nombre = "Altar G2",
            descripcionCorta = "Altar en forma de serpiente bicéfala que representa a Kukulcán, la serpiente emplumada.",
            periodo = "Período Clásico Maya — reinado de Yax Pasaj Chan Yopaat",
            material = "Piedra volcánica tallada en bulto redondo",
            sitioOrigen = "Originalmente en la Plaza de las Estelas; hoy en el Museo de Escultura de Copán",
            alturaRealMetros = 1.3f,
            factorEscalaAgrandado = 3f,
            historia = "El Altar G es en realidad un conjunto de tres piezas (G1, " +
                "G2 y G3) mandadas erigir por Yax Pasaj Chan Yopaat, el " +
                "decimosexto y último gobernante de la dinastía real de " +
                "Copán. Las tres representan a Kukulcán, la serpiente " +
                "emplumada de doble cabeza, tallada con un estilo tan realista " +
                "que parece un animal enroscado sobre sí mismo. En un extremo " +
                "emerge una serpiente \"esquelética\" de la que surge la deidad " +
                "Kʼawiil (asociada al relámpago y al linaje real), mientras que " +
                "del otro extremo emerge una serpiente \"con carne\" de la que " +
                "surge Pawahtun, deidad patrona de los escribas y sacerdotes. " +
                "El conjunto funcionaba como un umbral simbólico entre el " +
                "mundo terrenal y el sobrenatural.",
            archivoImagenReferencia = "target_altar_zoomorfo.jpg",
            archivoModelo = "altar_zoomorfo.glb",
            colorMarcadorHex = "#4B5D3A",
            formaMarcador = FormaMarcador.ALTAR,
            creditoFoto = "Dennis G. Jarvis",
            licenciaFoto = "CC BY-SA 2.0",
            urlFuenteFoto = "https://commons.wikimedia.org/wiki/File:Honduras-0281_-_Altar_G2_(2213597219).jpg"
        ),
        FiguraMaya(
            id = "escriba_sedente",
            nombre = "Figura de Pauahtun, \"Casa del Escribano\"",
            descripcionCorta = "Escultura sedente del dios Pauahtun, patrono de los escribas, sosteniendo sus instrumentos de escritura.",
            periodo = "Período Clásico Tardío — c. 780 d.C.",
            material = "Piedra caliza tallada",
            sitioOrigen = "Estructura 9N-82, grupo Las Sepulturas, Copán, Honduras",
            alturaRealMetros = 0.6f,
            factorEscalaAgrandado = 6f,
            historia = "Esta figura sedente proviene de la Estructura 9N-82 en Las " +
                "Sepulturas, el barrio residencial de la élite de Copán, " +
                "construida hacia el 780 d.C. El edificio es conocido como " +
                "\"Casa del Escribano\" o \"Casa de los Bacabs\" porque su fachada " +
                "estaba decorada con varios bustos de Pauahtun sosteniendo " +
                "instrumentos de escritura: una valva de concha usada como " +
                "recipiente de tinta y un estilete o pincel. Pauahtun era una " +
                "deidad vinculada a los escribas y sacerdotes, y en su aspecto " +
                "de \"Bacab\" se le representaba como una de las cuatro deidades " +
                "que sostenían las esquinas del cielo. Que una residencia tuviera " +
                "esta decoración sugiere que sus habitantes pertenecían a un " +
                "linaje de escribas o sacerdotes de alto estatus dentro de la " +
                "sociedad de Copán.",
            archivoImagenReferencia = "target_escriba_sedente.jpg",
            archivoModelo = "escriba_sedente.glb",
            colorMarcadorHex = "#C79A3E",
            formaMarcador = FormaMarcador.FIGURA_SENTADA,
            creditoFoto = "Stefan Krasowski",
            licenciaFoto = "CC BY 2.0",
            urlFuenteFoto = "https://commons.wikimedia.org/wiki/File:Pauah_Tun_scribe_figure,_Cop%C3%A1n,_Honduras.jpg"
        )
    )

    fun porId(id: String): FiguraMaya? = figuras.firstOrNull { it.id == id }
}
