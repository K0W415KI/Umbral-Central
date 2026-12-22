**Veredicto (QA del 22/12/2026): APTO en emulador.** La 1.7.3 corrige un solo defecto, el del actualizador (QA-10). Suite completa en verde y flujo probado de punta a punta contra el release publicado.

# Informe de QA: Umbral Central 1.7.3 (actualizador)

## Qué pasaba (QA-10, medio)

Cuando Android exige confirmar una instalación en pantalla, la Central intentaba abrir esa pantalla desde segundo plano. Android lo bloquea («Background activity launch blocked») y la actualización quedaba para siempre en «Esperando que alguien confirme la instalación en la pantalla de la Central», sin nada que tocar ni en la Central ni en el celular.

- **A quién le pasa:** a una Central instalada por cable o desde un APK bajado a mano (como la instala alguien nuevo), hasta que se le permite instalar apps. Está en la 1.7.0 y en la 1.7.2.
- **A quién no:** a una Central que ya se actualizó sola alguna vez y figura como su propio instalador. Esa sigue actualizándose sin preguntar.
- **Cómo se encontró:** al pedir «Actualizar ahora» desde el panel contra una Central 1.7.0 recién instalada en el emulador.

## Qué cambia

1. **Aviso que se toca.** Si Android pide confirmación, la Central deja el aviso «Falta confirmar la actualización de la Central». Tocarlo abre directamente la pantalla de Android. Va en un grupo propio para que no se junte con el aviso fijo «Central activa».
2. **Botón en la pantalla de la Central.** Mientras haya una versión nueva (esperando confirmación o simplemente disponible), la pantalla muestra el aviso con «Instalar». Así la Central se puede actualizar desde su propia pantalla, sin panel ni Umbral.
3. **Estados claros** para el panel y Umbral: «Falta confirmar la instalación en la pantalla de la Central: tocá el aviso o abrí la app de la Central y tocá «Instalar»» y, si se canceló, «No se instaló: se canceló la confirmación… Si recién le diste permiso para instalar, tocá «Instalar» otra vez».
4. **Instalaciones trabadas:** antes de empezar una instalación se descartan las propias que quedaron sin terminar (hacían que Android pidiera confirmar la siguiente).

## Cómo se probó

- **Suite:** `testDebugUnitTest`, 172 pruebas, 0 fallas, 1 omitida (el arnés). Nuevas: `ActualizadorConfirmacionTest` (4).
- **Emulador** (`UmbralC_API34`, Android 14, con internet): el código de esta rama compilado como 1.7.1 (`-PcentralVersionName=1.7.1 -PcentralVersionCode=15`, firma fija), para que encuentre la 1.7.2 publicada en Releases.

| Paso | Resultado | Evidencia |
|---|---|---|
| Con la Central en segundo plano, «Buscar» y «Actualizar ahora» por la API del panel | ✅ Encuentra la 1.7.2, la baja y verifica la firma; el estado pasa a «Falta confirmar la instalación…» | — |
| Queda el aviso, separado del fijo | ✅ | `U-01` |
| Tocar el aviso abre la pantalla de Android | ✅ (pide permitir que la Central instale apps: es lo normal la primera vez) | `U-03` |
| Cancelar | ✅ Estado «No se instaló: se canceló… tocá «Instalar» otra vez»; el aviso se va | — |
| La pantalla de la Central ofrece «Instalar» | ✅ Esperando confirmación (`U-02`) y con versión nueva disponible (`U-05`) | `U-02`, `U-05` |
| Con el permiso dado, «Instalar» desde la pantalla | ✅ Pasó a la 1.7.2 en segundos, sin más preguntas, y el servicio volvió solo | — |

Lo que se vio de Android y no depende de la Central: ir a Ajustes a dar el permiso de instalar cancela la instalación en curso, así que hay que tocar «Instalar» otra vez (el estado lo dice).

No se probó: la actualización automática diaria con el celular quieto (no cambia en esta versión) ni otros Android que el 14.
