# Avisa (asistente administrativo)

App Android que funciona como asistente administrativo personal: le doy
órdenes escritas o por voz en español, me programa recordatorios que suenan
aunque la app esté cerrada, abre y maneja otras apps del teléfono (WhatsApp,
Gmail, Calendario, Reloj, Maps…) y **muestra lo que me dice en el fondo de
pantalla** del celular, tanto en la pantalla de inicio como en la de bloqueo.

## Estado del proyecto

Compila (`gradle assembleDebug`) y pasan las pruebas del intérprete de
órdenes (`gradle testDebugUnitTest`). Todavía **no la he probado en un
teléfono físico**: falta revisar en un dispositivo real el fondo de pantalla
animado, las alarmas y el reconocimiento de voz.

## Qué hace

### 1. Avisa (pestaña principal)
Escribo o dicto (botón 🎤) una orden y Avisa la ejecuta. Si la dicté,
también me responde en voz alta (se puede silenciar). Ejemplos que entiende:

| Orden | Qué pasa |
|---|---|
| «Recuérdame pagar la luz mañana a las 8» | Crea un recordatorio con alarma |
| «Recuérdame llamar a Juan en 20 minutos» | Recordatorio relativo |
| «Recuérdame tomar la pastilla todos los días a las 9 pm» | Recordatorio diario |
| «Recuérdame pagar la renta cada lunes a las 7 am» | Recordatorio semanal |
| «¿Qué tengo pendiente?» | Lista los pendientes (y los pone en el fondo) |
| «Abre WhatsApp» / «Abre Excel» | Abre la app |
| «Manda un WhatsApp al 9988-7766 diciendo ya voy» | Deja el mensaje escrito en WhatsApp |
| «Envía un correo a jefe@empresa.com asunto Informe diciendo adjunto el informe» | Redacta el correo |
| «Agenda una reunión con el equipo el 3 de octubre a las 10» | Abre el evento listo en Calendario |
| «Pon una alarma a las 6 de la mañana» | Programa la alarma en la app de Reloj |
| «Llama al 9988-7766» | Abre el marcador con el número |
| «Cómo llego a la municipalidad» | Abre la ruta en Maps |
| «Busca el tipo de cambio del dólar» | Busca en Google |

Entiende fechas y horas como *hoy, mañana, pasado mañana, el lunes, el 15/10,
el 3 de octubre, a las 8:30, a las 3 y media, de la tarde, 9 pm, al mediodía,
en media hora, en 2 horas*. Si digo «a las 3» sin aclarar, entiende 3 de la
tarde; si digo «a las 8» y ya pasaron las 8 de la mañana, entiende 8 de la noche.

### 2. Recordatorios (pestaña *Pendientes*)
- Se crean por voz/texto o con el botón **+** (fecha, hora, repetición y, si
  quiero, una app para abrir directo desde el aviso: p. ej. «Enviar planilla»
  → botón «Abrir Excel»).
- Suenan con `AlarmManager` aunque la app esté cerrada, y se reprograman
  solos al reiniciar el teléfono.
- La notificación trae botones **Hecho** y **Posponer 10 min**.
- Los vencidos se marcan en rojo.

### 3. Apps (pestaña *Apps*)
Lanzador con buscador. Las apps que marco con ★ quedan arriba como «Mis apps
de trabajo» y se pueden vincular a recordatorios.

### 4. Fondo de pantalla de Avisa
Un *live wallpaper* que muestra:
- la hora y la fecha;
- **el último mensaje de Avisa, en grande** (cada recordatorio que suena
  aparece en naranja hasta que lo marco como hecho);
- los próximos 4 pendientes;
- cuántos mensajes sin leer tengo por app (si activo el acceso a notificaciones).

Se actualiza solo cada vez que Avisa dice algo. Se activa desde
*Ajustes → Poner como fondo*, y ahí mismo puedo elegir una foto mía de fondo.

## Permisos (se activan en la pestaña *Ajustes*)

| Permiso | Para qué |
|---|---|
| Notificaciones | Avisos de los recordatorios |
| Alarmas exactas | Que suenen a la hora exacta (sin él, Android puede atrasarlos) |
| Acceso a notificaciones *(opcional)* | Contar mensajes sin leer de otras apps; no guarda su contenido |
| Batería sin restricciones *(recomendado)* | En Xiaomi, Realme, Samsung, etc., evita que el sistema mate las alarmas |

## Límites

- **No envía mensajes ni llama por sí sola.** Deja el WhatsApp, el correo, la
  llamada o el evento listos y yo toco «Enviar», «Llamar» o «Guardar».
- El intérprete de órdenes funciona con reglas, sin internet ni IA. Entiende
  las frases de la tabla y variaciones cercanas; si no entiende, lo dice y
  muestra ejemplos.
- Llamar «a mamá» por nombre abre el marcador, pero no busca el contacto.
- En algunas marcas, el fondo animado no se puede poner sólo en la pantalla
  de bloqueo; depende del sistema del fabricante.

## Cómo compilar

1. Abrir la carpeta `Avisa/` en Android Studio.
2. Dejar que sincronice Gradle.
3. Ejecutar en un teléfono con Android 8.0 o superior.

Desde la terminal: `gradle assembleDebug` (el APK queda en
`app/build/outputs/apk/debug/`) y `gradle testDebugUnitTest` para las pruebas.

## Estructura

```
app/src/main/java/hn/avisa/
├── ActividadPrincipal.kt         # Pestañas: Avisa, Pendientes, Apps, Ajustes
├── AppAvisa.kt                   # Inicializa el almacén y el canal de notificaciones
├── asistente/
│   ├── InterpreteComandos.kt     # Texto en español → Accion (probado con JUnit)
│   ├── Accion.kt                 # Lo que Avisa puede hacer
│   ├── EjecutorAcciones.kt       # Accion → intents a WhatsApp, Gmail, Calendario…
│   └── Apps.kt                   # Apps instaladas y búsqueda por nombre
├── datos/
│   ├── Almacen.kt                # Estado compartido (StateFlow + SharedPreferences)
│   └── Recordatorio.kt           # Modelos de datos
├── recordatorios/                # AlarmManager, notificaciones, reinicio del teléfono
├── fondo/                        # Live wallpaper y cómo se dibuja
├── notificaciones/               # Conteo de mensajes sin leer de otras apps
└── interfaz/                     # Pantallas Compose y tema
```
