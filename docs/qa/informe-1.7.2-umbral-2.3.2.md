**Veredicto (QA del 22/12/2026, dos rondas): APTO en emuladores. Falta sólo la prueba en la Central de la casa.**

- La migración 1.6.2 → 1.7.2 con el grupo del issue #10 se resolvió **sólo con la interfaz** por los dos caminos (pantalla de la Central y panel web), con los APK de release firmados con la clave fija.
- También se probó la actualización **1.7.0 → 1.7.2**, que es la que va a hacer una Central ya publicada.
- El QA encontró **9 cosas** (2 medias y 7 menores). **8 están corregidas**, cada una con su test y verificada otra vez en el emulador. La novena (QA-6) es una decisión de diseño que queda como está, explicada.
- Se hizo el **QA manual de la 1.7.1 y la 2.3.1** que estaba pendiente desde el 16/12 (m4, m8, m9 y n2). m5 no se puede emular.
- Las suites están en verde con el código final.

Lo que este informe **no** cubre:
- **La Central real de la casa.** La prueba la hace el dueño: los pasos están en la sección 6.
- **m5 (nombre MagicDNS en la invitación)** y **un invitado real por Tailscale** (la prueba 7 del informe de la 2.3, aceptada como excepción). En los emuladores Tailscale se simuló sin su DNS; m5 queda cubierto por `NombreTailscaleTest`.

# Informe de QA: Umbral Central 1.7.2 y Umbral 2.3.2 (issue #10)

## 0. Qué se probó

- **Código:** Central `b706ecf` y Umbral `a90aef4` (segunda ronda; la primera fue con `fdbebbf` y `303e0a1`), rama `claude/epic-johnson-48o4zj` en los dos repos (PR K0W415KI/Umbral-Central#11 y K0W415KI/Umbral#12). Las dos ramas traen además la 1.7.1 y la 2.3.1 (`claude/invitacion-magicdns`, PR K0W415KI/Umbral-Central#8 y K0W415KI/Umbral#11).
- **APK:** release con R8 y la clave fija (`assembleRelease`): Central 1.7.2 (versionCode 16) y Umbral 2.3.2 (16). Los de partida se bajaron de Releases: Central `v1.6.2` y Umbral `v2.2.2`. Los cuatro tienen el mismo certificado, así que `install -r` conserva los datos.
- **Emuladores** (imágenes Google APIs x86_64):
  - **C:** `UmbralC_API34`, Android 14: la Central. En la segunda ronda también hizo de celular invitado (prefijo `G` en la evidencia).
  - **B:** `UmbralB_API29`, Android 10: el celular del dueño.
  - Un tercer miembro («TCL T610K») se dio de alta con un pedido HTTP, sin celular: sirve para comprobar que a los demás no se los toca.
- **Panel web:** en un navegador de la PC, en `http://127.0.0.1:47812`.
- **Evidencia:** [`docs/qa/evidencia-1.7.2/`](evidencia-1.7.2/). Cada paso de los emuladores tiene captura (`.png`) y el texto de la pantalla (`.txt`, con `uiautomator dump`). Del panel hay capturas (`.jpg`). El prefijo es el equipo: `C` la Central, `B` el celular, `P` el panel.
- **Usuarios y claves:** todos de prueba, creados en los emuladores (`juan` para la cuenta del panel de la 1.6 y `duenio` para el usuario nuevo del dueño).

### 0.1 Resultado por paso del guion («Pendiente para la PC» del PR #11)

| Paso | Resultado | Evidencia |
|---|---|---|
| 1. Compilar 1.7.2 y 2.3.2 de release; bajar 1.6.2 y 2.2.2 | ✅ Misma firma en los cuatro | — |
| 2. Red entre emuladores | ⚠️ **El guion no alcanzaba:** por 127.0.0.1 la 1.6.2 contesta 403 `solo_tailscale` y no da de alta a nadie. Se simuló Tailscale (sección 1). | `C-02` |
| 3. Armar la 1.6.2: activar, batería, cuenta del panel | ✅ | `C-01`, `P-01` |
| 4. Primer vínculo: administra | ✅ | `B-01` |
| 5. «Reinstalación»: miembro nuevo sin rol; dos registros del mismo modelo | ✅ | `B-02`, `P-01` |
| 6. Snapshots `antes-de-172` | ✅ Se restauraron dos veces | — |
| 7. Actualizar; aparece el problema del issue | ✅ En B no están «Invitar a alguien» ni «Administrar la Central» | `C-03`, `B-03`, `B-04` |
| 8.1 «Elegir quién administra»: los dos registros se distinguen | ✅ Por «último uso» y «vinculado» | `C-04` |
| 8.2 «Quitar administrador» del viejo, deshabilitado | ✅ Con «Es la única persona que administra: nombrá a otra antes.» | `C-05` |
| 8.3 Nombrar al registro reciente; la confirmación muestra modelo y último uso | ✅ | `C-06`, `C-07` |
| 8.4 En B aparecen los botones y llega la novedad | ✅ los botones. ❌ **El aviso no le llegaba al nombrado (QA-3)**: corregido y verificado | `B-06`, `B-07`, `B-30` |
| 8.5 Revocar desde Umbral el dispositivo del viejo: las dos advertencias | ✅ las advertencias. ❌ **Botones encimados (QA-4)**: corregido y verificado | `B-09`, `B-10`, `B-32` |
| 8.6 «Sacar a … de la casa»: el nuevo queda como único administrador | ✅ El TCL no cambió | `B-11`, `C-08` |
| 9.1 Panel con `juan`: el viejo con «Administra» y «Vos (esta sesión)» | ✅ Al entrar de nuevo. Con la sesión abierta desde antes de actualizar, la cuenta todavía no era de nadie (ver 3.1) | `P-02` |
| 9.2 Nombrar desde el panel; confirmación con modelo, vinculado y último uso | ✅ | `P-03` |
| 9.3 Revocar el dispositivo del viejo: dos advertencias; «Revocar sólo el dispositivo» | ✅ | `P-04` |
| 9.4 Aviso «Hay administradores sin dispositivos…» y «Sin dispositivos» | ✅ En Personas, en «Este celular» y en la pantalla de la Central | `P-05`, `C-09` |
| 9.5 Sacar al viejo: «Sos vos: este panel se cierra» y «Saliste de la casa» | ✅ la advertencia. ❌ **El mensaje final no se veía (QA-1)**: corregido y verificado | `P-06`, `P-07`, `P-10` |
| 9.6 Crear usuario en Umbral y entrar al panel con ese | ✅ | `B-20`, `B-21` |
| 10. Ficha de una persona con un solo dispositivo › Sacar | ✅ Sin usuario: «sale de la casa»; Cancelar no saca nada | `B-14`, `B-15`, `B-16` |
| 11. Un miembro común no ve nada de esto | ✅ Casa no ofrece invitar ni administrar; el ícono de la Central pide usuario y contraseña | `B-04`, `B-05` |
| Aviso de administradores sin uso hace más de 7 días | ✅ Adelantando 8 días el reloj de C. ❌ **No se actualizaba con la pantalla abierta (QA-2)**: corregido y verificado | `C-10`, `C-11`, `C-20`, `C-21` |

### 0.1 bis Segunda ronda (con los arreglos, APK finales)

| Prueba | Resultado | Evidencia |
|---|---|---|
| Camino 1 completo otra vez, con el código final | ✅ Nombrar desde la pantalla de la Central; al nombrado le llega «… ahora administra la casa · Desde la pantalla de la Central.» | `C-30`, `B-43` |
| «Celulares vinculados» marca **este celular** (QA-7) | ✅ | `B-40` |
| Revocar el propio celular: lo avisa (QA-7). Cancelar | ✅ | `B-41` |
| Revocar el dispositivo del registro viejo (sin usuario: sale de la casa) | ✅ Queda anotado «… ya no es parte de la casa (administraba) · Desde Umbral, por …» (QA-5) y le llega al administrador | `B-42`, `B-43` |
| Paso 10 con una persona **con usuario** (invitada de verdad, «Ana») | ✅ «se queda sin dispositivos. Con su usuario puede volver a entrar»; tres botones apilados | `B-45`, `B-46` |
| Paso 10 con una persona **administradora** | ✅ Suma la advertencia de que sigue administrando | `B-47` |
| **m9** (2.3.1): enlace de invitación a una dirección ajena | ✅ No se abre: «Ese enlace de invitación no es de una Central de casa: no se abrió.» | `G-01` |
| Invitación real: crear en B, abrir en el invitado, unirse | ✅ | `B-44`, `G-02`, `G-03` |
| **m4** (1.7.1): `invitacion_usada` sólo para administradores | ✅ Al dueño le llega «Ana se unió a la casa»; la novedad es `soloAdmin` | `B-45` (texto), novedades |
| Nombrar administradora desde la ficha de Umbral | ✅ En el celular de Ana aparece «administra»; novedad «Desde Umbral, por …» | `G-04` |
| Salir de la casa por cuenta propia | ✅ Al administrador le llega «Ana ya no es parte de la casa (administraba) · Salió por su cuenta, desde Umbral.» | `G-05` |
| **m8** (1.7.1): invitación vencida (24 horas, reloj adelantado 25) | ✅ En Umbral: «La invitación venció. Pedile una nueva a quien te invitó.» Por HTTP, 410 `codigo_vencido` las dos veces | `G-06`, `G-07` |
| **n2** (2.3.1): error de la Central con su motivo (grupo ilegible) | ❌ **A un celular de la casa le llegaba 401 y Umbral decía «ya no reconoce este celular» (QA-9)**: corregido y verificado. Ahora 503 con motivo, aviso en la pantalla de la Central y en Umbral «La Central no puede leer los datos de la casa…» | `C-32`, `G-08`, `B-48` |
| Umbral 2.3.2 con la **Central 1.7.0** publicada | ✅ Confirmación simple, sin avisos de más; «este celular» se marca igual | `B-50`, `B-51` |
| **Actualizar 1.7.0 → 1.7.2** con `install -r` | ✅ Conserva la casa, el servicio vuelve solo sin abrir la app, aparece «Elegir quién administra» con los datos correctos | `C-40`, `C-41` |

No se probó a mano:
- **m5** (nombre MagicDNS): necesita el DNS de Tailscale (100.100.100.100), que no existe en los emuladores.
- El aviso en el celular de la persona nombrada cuando ese celular es Android 13 o más y todavía no dio el permiso de notificaciones (en el invitado de la prueba no estaba dado; el aviso sí se vio en B, Android 10).

### 0.2 Suites

| Repo | Antes del QA (con la fusión) | Primera ronda | Código final |
|---|---|---|---|
| Central `testDebugUnitTest` (1.7.2) | 165, 0 fallas, 1 omitida (el arnés) | 167, 0 fallas | **168 pruebas, 0 fallas, 1 omitida** |
| Central, rama de la 1.7.1 con `main` (PR #8) | — | — | **149 pruebas, 0 fallas, 1 omitida** |
| Umbral `:app:testDebugUnitTest` | 133, 0 fallas, 6 omitidas (el E2E sin la Central viva) | 137, 0 fallas | **139 pruebas, 0 fallas, 6 omitidas** |
| Umbral `:camaras` | 15, 0 fallas | 15, 0 fallas | 15, 0 fallas |

`assembleRelease` compila en los dos repos. De `screenshots/` sólo se commitearon en Umbral las capturas 18 y 19, que cambiaron por el arreglo de QA-4; las demás diferencias eran del render de esta PC.

## 1. Cómo se armó: Tailscale simulado entre emuladores

La Central 1.6 sólo da de alta miembros por `POST /api/v1/vincular` **con origen de Tailscale** (100.64.0.0/10), y sólo acepta un `Host` que sea suyo o de loopback. Con `adb forward`, como proponía el guion, todo llega como 127.0.0.1: Umbral 2.2.2 se queda con la clave compartida del QR y nunca aparece en el grupo. Para reproducir el caso real:

- **C** recibe dos direcciones más en su Wi-Fi: `100.100.1.1` (la «IP de Tailscale» de la Central) y `100.100.1.2`. Un relevo con `nc` escucha en 47900 y reenvía a `100.100.1.1:47812` con origen `100.100.1.2`. La Central muestra «Tailscale: 100.100.1.2» y anota «Último pedido … por Tailscale».
- **B** tiene esas dos direcciones en `lo` y otro relevo que las lleva, por `adb reverse` y `adb forward`, al relevo de C. Umbral usa `100.100.1.1` como si fuera la Central por Tailscale, con el `Host` correcto.
- El enlace de la 1.6 se armó con `h=100.100.1.1`. Así Umbral 2.2.2 pide su clave propia y queda como miembro: el primero administra, y después de `pm clear` y de abrir el mismo enlace, el mismo celular entra como **miembro nuevo sin rol**, igual que en el caso real.
- En B hay un paquete vacío `com.tailscale.ipn` (Umbral sólo comprueba que esté instalado).

Todo esto vive sólo en los emuladores y en la PC de pruebas; nada está en los repos.

Diferencias con el caso real que conviene tener presentes:
- Los dos registros se distinguen por **minutos** (09:40 y 09:42), no por días.
- Los miembros migrados no tienen nombre propio: se llaman como el modelo («Google Android SDK built for x86_64»). Por eso los títulos de los diálogos salen largos, y así apareció QA-4.
- Los emuladores arrancaron con `-gpu swiftshader_indirect`: con la GPU del equipo se colgaban al iniciar.

## 2. Hallazgos

### Resumen

| # | Severidad | Dónde | Estado | Commit | Test |
|---|---|---|---|---|---|
| QA-1 | **Medio** | Central, panel | **Corregido.** Al sacar a la persona de la sesión no se veía «Saliste de la casa…» si no quedaba ningún usuario. | Central `fdbebbf` | `AdministradorFantasmaTest.alSacarAlRegistroViejoNoQuedaUsuarioYElMotivoDeSalidaSeVeIgual` |
| QA-2 | Menor | Central, pantalla | **Corregido.** El aviso de administradores sin uso y «Elegir quién administra» no se actualizaban con la pantalla abierta. | Central `fdbebbf` | `AdministradorFantasmaTest.guardarElGrupoAvisaALaPantallaDeLaCentral` |
| QA-3 | Menor | Umbral, avisos | **Corregido.** A quien nombran administrador no le llegaba el aviso, y `rol_cambiado` iba al canal de Equipos. | Umbral `303e0a1` | `RolCambiadoTest` (3) |
| QA-4 | Menor | Umbral, diálogos | **Corregido.** Con un nombre largo, «Cancelar» quedaba encimado con «Sacar a … de la casa». | Umbral `303e0a1` | `UltimoDispositivoTest.conUnNombreLargoLosBotonesNoSeEnciman` (falla sin el arreglo) |
| QA-5 | Menor | Central | **Corregido.** Sacar a una persona o revocar un dispositivo no dejaba rastro en las novedades. | Central `50031e0` | `AdministradorFantasmaTest.sacarAAlguienYRevocarUnDispositivoQuedanEnLasNovedades` |
| QA-6 | Menor | Central | **Queda como está** (decisión de diseño, explicada abajo). La cuenta de la 1.6 la hereda el administrador más antiguo. | — | `PuntaAPuntaTest.laCuentaUnicaPasaAlAdministradorMasAntiguo` (ya existía) |
| QA-7 | Menor | Umbral | **Corregido.** «Celulares vinculados» no marcaba cuál es «este celular». | Umbral `70f5716` | `UltimoDispositivoTest.marcaEsteCelularYLaPersonaDeLaSesion`, `avisaAntesDeRevocarEsteCelular` |
| QA-8 | Menor | Umbral | **Corregido.** Sacar a la persona dueña de la sesión de «Administrar la Central» no avisaba antes. | Umbral `70f5716`, `a90aef4` | `UltimoDispositivoTest.marcaEsteCelularYLaPersonaDeLaSesion` |
| QA-9 | **Medio** | Central | **Corregido.** Con el grupo ilegible, a un celular de la casa se le contestaba 401 y Umbral pedía volver a vincularlo. | Central `b706ecf` | `GrupoIlegibleTest.grupoIlegibleNoDejaLaCasaAbierta` |
| G-1 | Guion | PR #11 | Corregido en este informe: la red por 127.0.0.1 no reproduce el caso (sección 1). | — | — |

No hubo bloqueantes ni mayores.

### QA-1. Medio: al sacar al registro viejo desde el panel, no se ve por qué se cerró

**Pasos:** camino 2 completo (9.1 a 9.5), con la casa migrada de verdad desde la 1.6.2.

**Qué pasaba:** la cuenta de la 1.6 es el único usuario de la casa y la hereda el registro viejo. Al sacarlo desde el panel, `GET /api/v1/sesion` pasa a `hayUsuario: false`, el panel oculta el formulario de entrada, y el motivo («Saliste de la casa: el panel se cerró.») estaba **dentro** de ese formulario. Quedaba sólo «Todavía no hay usuario. En la Central tocá Administrar desde otro equipo…», como si la casa fuera nueva (`P-07`). En la nube no se vio porque en esa casa de prueba quedaba otra persona con usuario.

**Arreglo:** el motivo va en un elemento aparte (`#motivo-salida`), y «Todavía no hay usuario» dice las dos salidas: crear el usuario en Umbral (*Casa › Crear usuario*) o, con el celular de la Central en la mano, el código de «Administrar desde otro equipo». Verificado en el emulador (`P-10`).

### QA-2. Menor: la pantalla de la Central no se enteraba de los cambios del grupo

**Pasos:** con la pantalla de la Central abierta, revocar desde el panel el único dispositivo de un administrador; o adelantar 8 días el reloj y usar Umbral desde el celular del administrador.

**Qué pasaba:** la pantalla releía el grupo sólo al volver a primer plano o al abrir «Elegir quién administra». El aviso «Hay administradores sin dispositivos o sin uso…» no aparecía ni se iba solo (`C-11`: el administrador ya había usado su celular y el aviso seguía).

**Arreglo:** cada vez que se guarda el grupo sube `Almacen.cambios`, que es lo que la pantalla ya observaba para los equipos, y relee el grupo. Verificado: el aviso apareció solo al revocar desde el panel (`C-20`) y se fue solo al sacar a la persona (`C-21`).

### QA-3. Menor: a quien nombran administrador no le llegaba el aviso

**Qué pasaba:** la Central anota `rol_cambiado` con la persona nombrada en `miembro`, y Umbral no muestra las novedades que hablan de uno mismo (está pensado para «llegó» y «salió»). En el caso del issue el único otro administrador es el registro fantasma, así que no se enteraba nadie. Además el tipo no tenía canal y caía en «Equipos».

**Cómo se encontró:** en el camino 1 el aviso no apareció en B. Esa observación sola no alcanzaba (Umbral pide las novedades al abrir la app o cada 15 minutos, y sólo se había tocado «Actualizar»); la causa salió de leer `Avisos.aMostrar`.

**Arreglo:** `rol_cambiado` se muestra aunque hable de uno mismo y va al canal de Casa. Verificado en el emulador: al reabrir Umbral llegó «… ahora administra la casa · Desde el panel web.» por el canal `casa` (`B-30`).

### QA-4. Menor: botones encimados en las confirmaciones

**Qué pasaba:** en «¿Revocar … de …?» (Administrar la Central) con un nombre largo, «Sacar a … de la casa» ocupa dos renglones y «Cancelar», que iba aparte, quedaba encima (`B-10`). Los dos son botones de texto pegados y uno es destructivo.

**Arreglo:** los tres botones van en una sola columna, en las dos confirmaciones (la de Administrar la Central y la de la ficha de Casa). De paso, la lista de «Celulares vinculados» muestra cuándo se vinculó cada uno (antes sólo el último uso, y los dos registros del mismo modelo se distinguían peor) y su texto ya no dice que las apps se vinculan solas. Verificado (`B-31`, `B-32`).

### QA-5. Menor: sacar gente o revocar dispositivos no dejaba rastro

Los cambios de rol quedaban en las novedades con su origen, pero sacar a una persona o revocarle un dispositivo no anotaba nada. **Arreglo:** `persona_sacada` y `dispositivo_revocado`, sólo para quienes administran, con el origen (panel, código de la Central, Umbral y quién, o «Salió por su cuenta»). Sacar un dispositivo propio no se anota. Umbral los muestra en el canal de Casa. Verificado en el emulador (`B-43`, `G-05`).

### QA-6. Menor: quién hereda la cuenta de la 1.6 (queda como está)

Al entrar con la cuenta única de la 1.6, la hereda el administrador más antiguo sin usuario: en el caso del issue, el registro fantasma. Se probó cambiar la regla a «el de uso más reciente» y **se descartó**: en una casa normal con dos administradores, la cuenta del panel pasaría a quien usó el celular último y no a quien armó la casa (lo marcó un test existente). La regla actual es la documentada y la correcta por defecto. En el caso del issue no rompe nada: se nombra al registro bueno con «Elegir quién administra», se saca al viejo y el dueño crea su usuario en Umbral. Si se quiere ir más lejos, el panel podría preguntar a quién pasa la cuenta cuando hay más de un administrador sin usuario; es una decisión del dueño del producto.

### QA-7 y QA-8. Menores: revocarse a uno mismo sin darse cuenta

Con dos registros del mismo modelo, «Celulares vinculados» no decía cuál es el celular que se tiene en la mano, y sacar a la persona con la que se había entrado a administrar terminaba en «La sesión venció o la contraseña cambió». **Arreglo:** la lista marca «Este celular»; la confirmación avisa «Es este celular: al revocarlo, Umbral deja de entrar a la casa desde acá» o, si es otra persona pero es la de la sesión, que la pantalla se va a cerrar. Funciona también con una Central 1.7.0 (`B-50`). Verificado (`B-40`, `B-41`).

### QA-9. Medio: con el grupo ilegible, Umbral pedía volver a vincular el celular

**Pasos:** dejar ilegible el grupo guardado en la Central (el caso M4 del informe de la 2.3) y abrir Casa en un celular de la casa.

**Qué pasaba:** la Central no reconoce a nadie (bien) pero a la clave de un celular le contestaba 401 `clave`, igual que a una revocada. Umbral mostraba «La Central ya no reconoce este celular. Volvé a vincularlo», que es falso y empuja a hacer algo que no sirve. Además cada pedido contaba como intento fallido y podía bloquear la IP del celular. El 503 con su motivo sólo salía en el panel y en `/vincular`, y la pantalla de la Central no decía nada. Es justo lo que n2 (2.3.1) quería evitar del lado de Umbral: Umbral ya mostraba bien un 5xx, pero la Central no se lo mandaba.

**Arreglo:** a una credencial que no se reconoce por ese motivo se le contesta 503 `grupo_ilegible`, sin contarlo como intento; lo mismo al entrar con usuario, unirse y recuperar. La pantalla de la Central lo avisa. Verificado: Central (`C-32`), HTTP (`G-08`) y Umbral, que ahora dice «La Central no puede leer los datos de la casa. Revisala en su pantalla o en el panel.» (`B-48`). Cómo salir de ese estado sigue en el backlog (M4).

## 3. Observaciones

### 3.1 La cuenta de la 1.6 y «Vos (esta sesión)»
Con una sesión del panel abierta desde antes de actualizar, la cuenta `juan` todavía no es de ninguna persona: Personas no marca a nadie como «Vos» y todo funciona igual. Al cerrar sesión y volver a entrar, la hereda el registro viejo y aparece «Vos (esta sesión)», como dice el guion. Es lo esperado; QA-6 lo deja anotado.

### 3.2 Después de sacar al registro viejo
Si ninguna persona que administra tiene usuario, el panel queda en «Todavía no hay usuario». Se probaron las salidas: crear el usuario en Umbral y entrar al panel con ese (`B-21`), y abrir el panel con el código de «Administrar desde otro equipo», que ofrece «Creá tu usuario».

### 3.3 La regla de los 7 días
Como avisaba el PR, no marca el caso real enseguida. Lo que lo hace visible es ver los dos registros juntos con vinculado y último uso. La regla se comprobó aparte adelantando el reloj (`C-10`).

## 4. Qué quedó verificado y anda

- **Migración con los APK de release:** `install -r` de la 1.7.2 sobre la 1.6.2 conserva los datos, convierte los tres registros en personas con sus permisos y sus claves siguen valiendo. La sesión del panel abierta en la 1.6 sigue sirviendo.
- **El problema del issue se reproduce** y, sin esta versión, no tiene salida en la interfaz.
- **Camino 1 (pantalla de la Central):** lista ordenada por último uso, «Quitar administrador» deshabilitado con el motivo mientras hay uno solo, confirmación con la ficha completa y botón «Nombrar a …». El rol pasa enseguida: en Umbral aparecen «Invitar a alguien» y «Administrar la Central».
- **Camino 2 (panel):** Personas con rol, usuario, permisos y dispositivos; las confirmaciones muestran la ficha; al revocar el último dispositivo de un administrador salen las dos advertencias; el aviso de administradores sin dispositivos aparece en los tres lugares; sacar a la persona de la sesión lo advierte y cierra el panel.
- **Umbral 2.3.2:** las confirmaciones nuevas en «Administrar la Central» y en la ficha de Casa; Cancelar no cambia nada; la clave de la persona sacada deja de valer (401).
- **`ULTIMO_ADMIN`:** no se pudo quitar ni sacar al único administrador desde ninguna interfaz.
- **A los demás no se los toca:** el «TCL» quedó igual en los dos caminos.
- **Autorización:** como miembro común, Umbral no ofrece ninguna de estas acciones.

## 5. Lo que queda antes de publicar

1. **Prueba en la Central de casa** (sección 6).
2. **Orden de fusión.** En la Central: el PR #8 (1.7.1, ya sin conflictos con `main`) y después el #11. En Umbral: el #11 (2.3.1) y después el #12. Las ramas de la 1.7.2 y la 2.3.2 ya traen todo lo anterior.
3. **Qué publicar.** La 1.7.2 y la 2.3.2 incluyen la 1.7.1 y la 2.3.1: conviene publicar directamente esas dos y saltear las intermedias.
4. **Orden de publicación**, como en la 2.3: primero la Central, ver que la de la casa se actualice bien, y después Umbral. Umbral 2.3.2 anda con una Central 1.7.0 (probado: no avisa de más ni ofrece sacar a nadie).

## 6. Prueba en la Central de casa (la hace el dueño)

Nada de esto borra datos. Los pasos 4 y 5 cambian algo y se deshacen en el mismo paso.

**Antes de empezar**
1. Compilar los APK de release de esta rama en los dos repos (`./gradlew assembleRelease`) con la clave fija.
2. Tener a mano el usuario y la contraseña con los que se entra hoy al panel.

**Instalar**
1. En la Central: `adb -s <serie de la Central> install -r app-release.apk`. **No desinstalar:** `-r` conserva la casa. Si hay más de un equipo conectado por adb, el `-s` es obligatorio.
2. Abrir la app de la Central: tiene que decir «Atendiendo pedidos» y la versión 1.7.2 (en el panel, «Este celular»).
3. En el celular de uso diario, instalar Umbral 2.3.2 de la misma forma.

**1. Panel › Personas**
- Cada persona aparece con su rol, su usuario, sus permisos y sus dispositivos (modelo, vinculado y último uso).
- La propia figura con «Administra» y «Vos (esta sesión)».
- Si no hay administradores sin uso, no aparece ningún aviso amarillo arriba de Personas ni en «Este celular».

**2. Confirmaciones, sin cambiar nada**
- En otra persona, tocar «Nombrar administrador»: la ficha del diálogo muestra su nombre, su modelo, vinculado y último uso, y el botón dice «Nombrar a …». **Cancelar.**
- Si sos el único que administra, «Quitar administrador» y «Sacar de la casa» están deshabilitados en tu tarjeta, con la explicación.

**3. Pantalla de la Central**
- Tocar «Elegir quién administra»: la lista va de la persona de uso más reciente a la menos reciente, y tu celular muestra un último uso de hoy. Cerrar con «Listo».

**4. Cambio de rol reversible** (con una persona de confianza que tenga Umbral 2.3.2)
1. En el panel, nombrarla administradora.
2. En su celular, cerrar y abrir Umbral: le llega el aviso «… ahora administra la casa · Desde el panel web.» y en Casa ve «Invitar a alguien».
3. En tu Umbral también llega el aviso.
4. Quitarle el rol desde el panel: deja de ver «Invitar a alguien» y a vos te llega «… ya no administra la casa».
5. Con la pantalla de la Central abierta durante estos pasos, «Elegir quién administra» muestra el cambio sin cerrar la app.

**5. Revocar el último dispositivo** (con un celular o emulador descartable)
1. Invitarlo desde Umbral y que cree su usuario.
2. En el panel › Celulares vinculados › Revocar el suyo: avisa «se queda sin dispositivos». Tocar «Revocar sólo el dispositivo»: la persona queda con «Sin dispositivos».
3. En Personas, «Sacar de la casa».
4. Repetir con otra invitación desde Umbral: *Administrar la Central › Celulares vinculados › Revocar* (los tres botones tienen que verse uno debajo del otro) y, en Casa, la ficha de la persona › *Sacar*.

**6. Si algo sale mal**
- No quitarte el rol ni sacarte a vos mismo mientras seas el único administrador (la Central no lo permite, y está bien).
- Si el panel dice «Todavía no hay usuario»: en Umbral, *Casa › Crear usuario*, y entrar al panel con ese.
- Si quedás sin administrar: en la pantalla de la Central, «Elegir quién administra» y nombrarte.
- Volver a la 1.7.0 no hace falta para nada de esto; si hiciera falta, **no** desinstalar la app de la Central: se pierde la casa.

## 7. Notas del release (borrador)

**Central 1.7.2**
- **Recuperar al administrador:** si después de actualizar desde la 1.6 no ves «Invitar a alguien» en Umbral, en la pantalla de la Central tocá **Elegir quién administra** y nombrá al celular que usás (fijate el último uso).
- **Panel › Personas:** quién forma parte de la casa, con su rol, sus permisos y sus dispositivos. Desde ahí se nombra o se quita un administrador y se saca gente, siempre confirmando con la ficha de la persona.
- Revocar el último dispositivo de alguien lo avisa y ofrece sacarlo de la casa.
- Aviso cuando hay administradores sin dispositivos o sin uso hace más de 7 días.
- Sacar a una persona o revocar un dispositivo queda anotado para quienes administran.
- Si la Central no puede leer los datos de la casa, lo dice en su pantalla y a cada celular, en vez de pedir que se vuelva a vincular.
- Incluye la 1.7.1: nombre MagicDNS en las invitaciones, avisos de invitaciones usadas e invitaciones vencidas.

**Umbral 2.3.2**
- Sacar o revocar el último dispositivo de una persona avisa que se queda sin dispositivos y ofrece sacarla de la casa.
- Te avisa cuando te nombran administrador, y cuando sacan a alguien o le revocan un dispositivo (si administrás).
- «Celulares vinculados» marca cuál es este celular y avisa antes de revocarlo.
- Incluye la 2.3.1: invitaciones sólo a direcciones de casa o de Tailscale, nombre MagicDNS y errores de la Central con su motivo.
- **Actualizá primero la Central.**
