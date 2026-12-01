# ANALISIS.md — Pruebas de robustez y experimentos

Para cada escenario: (a) qué esperaba, (b) qué pasó realmente (con captura), (c) si hubo un bug y cómo lo corregí.

## Resumen

| # | Escenario | Resultado | Captura |
|---|---|---|---|
| E1 | Sin internet desde el inicio | Correcto | `e1_sin_internet.png`, `e1_recuperacion_internet.png` |
| E2 | Se cae la red al paginar | Correcto | `e2_error_paginacion.png` |
| E3 | Búsqueda sin resultados | Correcto | `e3_busqueda_vacia.png` |
| E5 | Rotación durante la carga | Correcto (falta confirmar el conteo en Logcat) | `e5_rotacion.png` |
| E6 | Secuencial vs. paralelo | Paralelo ~2,1 veces más rápido | `e6_secuencial.png`, `e6_paralelo.png` |

---

## E1 — Sin internet desde el inicio

**Cómo lo provoqué:** cerré la app, activé el modo avión antes de abrirla y entré a Home → Personajes.

- **(a) Esperaba:** que no hubiera crash ni pantalla en blanco: debía verse el `ErrorView` con un mensaje de conexión y el botón "Reintentar". Al reactivar la red y pulsar "Reintentar", la lista debía cargar.
- **(b) Qué pasó:** con el modo avión activo (se ve el ícono de avión en la barra de estado), Personajes mostró en rojo *"Sin conexión. Revisa tu internet e inténtalo de nuevo."* y el botón **Reintentar** ![E1 sin internet](screenshots/e1_sin_internet.png). En Logcat aparece una línea de nivel `E` con `Fallo de red: UnknownHostException`: el Repository atrapó la excepción en `safeCall`, la devolvió como `Result.failure` y el ViewModel la convirtió en `PersonajesUiState.Error`. `UnknownHostException` es una `IOException`, por eso `aMensajeUsuario()` la tradujo al mensaje de conexión. Después desactivé el modo avión y pulsé "Reintentar": Logcat muestra una segunda `GET people/?page=1` y la pantalla cargó la lista (Luke Skywalker, C-3PO, R2-D2, ...) ![E1 recuperación](screenshots/e1_recuperacion_internet.png).
- **(c) Bug y corrección:** no observé ningún bug; no hizo falta corregir nada.

Esto coincide con lo que respondí en el Tema 6 de `INVESTIGACION.md`: sin internet ocurre una `IOException`, no una `HttpException`.

---

## E2 — Se cae la red al paginar

**Cómo lo provoqué:** cargué la primera página, activé el modo avión y pulsé "Cargar más".

- **(a) Esperaba:** que los personajes ya cargados se conservaran y que apareciera el mensaje de error junto al botón "Reintentar" (`errorPaginacion`), sin reemplazar toda la pantalla por un error.
- **(b) Qué pasó:** en Logcat se ve la petición `GET people/?page=1` (exitosa), luego `GET people/?page=2` y enseguida `Fallo de red: UnknownHostException`. En pantalla, la lista **siguió visible** (en la captura está desplazada hacia abajo: se ven de R2-D2 hasta Obi-Wan Kenobi) y al final apareció el mensaje rojo *"Sin conexión. Revisa tu internet e inténtalo de nuevo."* con el botón **Reintentar** ![E2](screenshots/e2_error_paginacion.png). Esto ocurre porque, al fallar, `cargarMas()` hace `copy(cargandoMas = false, errorPaginacion = ...)` sobre el estado `Success` y conserva la lista. Si hubiera usado el estado `Error`, habría reemplazado toda la pantalla y perdido lo cargado.
- **(c) Bug y corrección:** no observé ningún bug. 

---

## E3 — Búsqueda sin resultados

**Cómo lo provoqué:** en Personajes escribí `xyz` y pulsé "Buscar".

- **(a) Esperaba:** un `EmptyView` con la consulta escrita, sin crash ni pantalla en blanco.
- **(b) Qué pasó:** Logcat muestra `GET people/?search=xyz` y la pantalla mostró *"Ningún registro del Holocrón coincide con «xyz»"*, con `xyz` todavía en el campo de búsqueda ![E3](screenshots/e3_busqueda_vacia.png). No es un error: la petición fue exitosa y la API devolvió `count: 0` con `results` vacío, así que el ViewModel emitió `PersonajesUiState.Empty(consulta)` y no `Error`.
- **(c) Bug y corrección:** no observé ningún bug.

---

## E5 — Rotación durante la carga

**Cómo lo provoqué:** abrí el detalle de Luke Skywalker y roté el emulador mientras se cargaba.

- **(a) Esperaba:** que no se perdiera el estado y que terminara mostrando el detalle completo. Como el ViewModel sobrevive a la rotación y `cargar(id)` ignora el mismo id, en Logcat debía aparecer **una sola** línea `Detalle 1 en ... ms`.
- **(b) Qué pasó:** después de rotar, la pantalla terminó mostrando el detalle completo de Luke Skywalker: altura 172 cm, peso 77 kg, nacimiento 19BBY, Masculino, planeta natal Tatooine y 4 películas (A New Hope, The Empire Strikes Back, Return of the Jedi y Revenge of the Sith) ![E5](screenshots/e5_rotacion.png). En Logcat se ven eventos de cambio de orientación (`finishDrawing of orientation change`), que confirman que la Activity se recreó. Líneas `Detalle 1 en ... ms` que vi tras la rotación: COMPLETAR (esperado: 1).
- **(c) Bug y corrección:** no observé ningún bug.


---

## E6 — Secuencial frente a paralelo

**Cómo lo medí:** creé temporalmente `obtenerDetalleSecuencial(id)` en el Repository (hace las mismas 6 peticiones una tras otra: personaje, planeta y 4 películas, con un `for`). Abrí el detalle de Luke Skywalker (id 1) varias veces con cada versión y anoté los milisegundos que imprime Logcat con el filtro `Holocron` ![Secuencial](screenshots/e6_secuencial.png) ![Paralelo](screenshots/e6_paralelo.png).

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 1349 | 363 |
| 2 | 844 | 308 |
| 3 | 532 | 634 |
| **Promedio** | **908** | **435** |

En la serie paralela hice un cuarto intento (238 ms). La tabla usa los tres primeros, como pide el enunciado; con los cuatro, el promedio paralelo sería 386 ms.

**Resultado:** la versión en paralelo fue unas **2,1 veces más rápida** (908 ms frente a 435 ms, unos 473 ms menos). Es una mejora clara, que justifica usar `async` y `awaitAll` dentro de `coroutineScope`.

**Comparación con mi estimación del Tema 5:** allí estimé unos 1800 ms en secuencial (6 peticiones × 300 ms) y unos 600 ms en paralelo (personaje y luego una ronda simultánea), es decir, una mejora de 3 veces. Lo medido fue menor en ambos casos y la mejora fue menor. Posibles razones:

- **Mi supuesto de 300 ms por petición era alto.** Con lo medido, 908 ms entre 6 peticiones son unos 150 ms por petición. Con ese valor, la estimación en paralelo sería de unos 300 ms (dos rondas de ~150 ms), y lo medido fue 435 ms de promedio (238 ms en el mejor intento).
- **El paralelo no es "gratis".** El tiempo de la ronda simultánea lo marca la petición más lenta de las 5, y el intento de 634 ms muestra que la latencia varía bastante entre una ejecución y otra. Además, las peticiones simultáneas pueden necesitar conexiones nuevas con su propio handshake TLS, mientras que en secuencial se reutiliza la misma conexión.
- **El primer intento es más lento (calentamiento).** En secuencial, el intento 1 tardó 1349 ms y el 3 tardó 532 ms: la primera vez se resuelve el DNS, se abre la conexión y se cargan clases; las siguientes se benefician de eso.
- **Dato extra:** el cliente HTTP de Retrofit (OkHttp) permite por defecto hasta 5 peticiones simultáneas al mismo servidor, y el detalle de Luke necesita justo 5 (planeta y 4 películas), así que todas pudieron salir a la vez. Con personajes de más películas (por ejemplo, C-3PO con 6), algunas peticiones tendrían que esperar.
