# INVESTIGACION.md — Holocrón Galáctico

## Tema 1 — Arquitectura recomendada por Google

**1. Capas y responsabilidades.** Para que el código de una app no sea un enredo gigante donde todo está mezclado, Google recomienda dividirlo en pisos o secciones (capas): una capa de UI (la parte visual), una capa de datos y, si la app es muy grande, una capa de dominio en el medio. La capa de UI es lo que el usuario ve y toca; en mi proyecto son los Composables (los elementos visuales en pantalla) y los ViewModels (los que guardan qué se está mostrando en ese momento). La capa de datos es la bodega que se encarga de ir a internet por la información; ahí vive el Repository, que es el que habla con la API. La capa de dominio sirve para guardar reglas de negocio muy complejas que se repiten en varios lados, pero en el Holocrón no la puse porque la lógica de la app es bastante directa.

**2. Fuente única de verdad.** Es una regla básica de orden: cada dato tiene un único jefe autorizado para cambiarlo, y el resto del programa solo puede mirarlo, no tocarlo. Esto evita que tengas dos partes de la app diciendo cosas distintas sobre el mismo dato. En mi código, el Repository es el único que manda sobre los datos que vienen de internet, y cada ViewModel es el único jefe del estado de su propia pantalla.**

**3. Mis clases en las capas.

```
UI:     MainActivity, HolocronNavHost, *Screen (Composables), *ViewModel, *UiState
Datos:  StarWarsRepository, StarWarsApiService, RetrofitClient, DTOs, Mappers, modelos
Transversal: HolocronApp, AppContainer (crean y entregan las dependencias)
Dirección de dependencias: UI -> Datos (nunca al revés)
```

**Fuentes**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y flujo de datos unidireccional

**1. Model, View y ViewModel con Compose.** Es una forma de repartir el trabajo en tres roles: el Model son los datos crudos y el código que los busca (el Repository y los modelos). La View son los Composables; son "tontos" a propósito porque solo dibujan lo que les pasan y avisan si alguien tocó un botón. El ViewModel es el intermediario: guarda la memoria de la pantalla, aguanta cuando giras el teléfono y traduce los clics del usuario en órdenes para el Model.

**2. Por qué `StateFlow` y no `MutableStateFlow`.** Porque solo el ViewModel tiene permiso de modificar los datos de la pantalla (MutableStateFlow es editable, StateFlow es solo de lectura). Si le diéramos permiso a la pantalla de cambiar el estado directamente, cualquier parte de la interfaz podría alterarlo sin avisar, se haría un desorden y sería imposible rastrear dónde nació un bug. Así respetamos la regla de un solo sentido: los datos bajan hacia la pantalla y los clics suben hacia el ViewModel.

**3. Por qué el estado sobrevive a la rotación.** Cuando giras el celular, Android literalmente destruye la pantalla actual (Activity) y la vuelve a crear desde cero para acomodarla al nuevo tamaño; si guardaras los datos ahí, se borrarían. El ViewModel, en cambio, vive en un espacio protegido aparte que sobrevive a esos giros. Por eso, cuando la pantalla se vuelve a dibujar, le pide los datos al ViewModel y todo sigue tal cual lo dejaste.

**Fuentes**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture

---

## Tema 3 — Patrón Repository, DTO y Mapper

**1. Qué resuelve el Repository.** Funciona como un intermediario o fachada: es la única puerta para pedir datos y esconde de dónde salen (si de internet o de memoria local). La gran ventaja es que si mañana cambia la API y nos mandan la información en otro formato, los ViewModels ni se enteran; yo solo arreglo el DTO, el mapper y el Repository, y las pantallas siguen funcionando sin tocarles una sola línea.

**2. DTO frente a modelo de dominio.** El DTO (Data Transfer Object) es un molde exacto de lo que llega de internet, con todo y sus defectos o textos raros. El modelo de dominio es la versión limpia, ordenada y con los tipos de datos correctos que usa mi app por dentro. Por ejemplo, con el peso (mass): en el DTO llega como texto (String) y puede decir "77", "unknown" o "1,358" (con coma). En mi modelo limpio lo convierto a número decimal opcional (Double?), quedando como 77.0, null y 1358.0.

**3. Dónde se limpian los datos.** Se limpian en la capa de datos, específicamente en el mapper (el traductor), porque es el lugar que sabe exactamente qué porquerías puede traer la API. Si hiciéramos esa limpieza en el Composable (la pantalla), tocaría repetir ese código en cada vista, sería un dolor de cabeza hacer pruebas y la parte visual sabría demasiado sobre cómo funciona el servidor. La pantalla solo debe preocuparse por qué mostrar si ve un null (por ejemplo, poner "Desconocido").

**Fuentes**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

---

## Tema 4 — Modelado de estados de UI

**1. Por qué `sealed interface`.** Si manejas el estado de la pantalla con varias variables Boolean sueltas (como estaCargando = true y huboError = false), tienes que estar pendiente todo el tiempo de no olvidar apagar una cuando prendes la otra. Con una sealed interface (una lista cerrada de opciones), la pantalla solo puede estar en un estado único a la vez. Además, al usar un when, Kotlin me obliga a cubrir todos los escenarios; si invento un estado nuevo, el programa ni siquiera compila hasta que lo agregue en la interfaz.

**2. Estados de la lista de personajes.**
- `Loading`: primera carga, o nueva búsqueda en curso.
- `Success` con lista y `hayMas = true`.
- `Success` con `hayMas = false` (última página o resultado de búsqueda).
- `Success` con `cargandoMas = true` (pidiendo la siguiente página).
- `Success` con `errorPaginacion` (falló "Cargar más", pero la lista se conserva).
- `Empty(consulta)`: la búsqueda no encontró nada.
- `Error(mensaje)`: falló la carga completa.

**3. Estado imposible.** Es una combinación absurda que en la vida real no tiene sentido, como que la app diga que está cargando (isLoading = true) y que al mismo tiempo ya falló (hasError = true). Usar Boolean sueltos permite que por un descuido ocurra ese bug; con sealed interface es matemáticamente imposible porque cada estado es una caja separada y solo puedes abrir una a la vez.

**Fuentes**
- https://developer.android.com/topic/architecture/ui-layer

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

**1. Concurrencia estructurada.** Significa que las tareas en segundo plano (coroutines) no andan sueltas por ahí como locas, sino organizadas en jerarquía de padres e hijos. El padre espera a que terminen sus hijos; si cancelas al padre, se cancelan todos los hijos, y si un hijo falla, le avisa al padre. Así evitamos que queden procesos fantasma gastando batería y memoria. viewModelScope es la zona de trabajo amarrada al ViewModel: si sales de la pantalla y se destruye, todo lo que corría ahí se cancela solo. coroutineScope { } crea un grupo interno que espera a que terminen todas sus tareas juntas y detiene las demás si una llega a fallar.

**2. `launch` frente a `async`.** launch es para lanzar una tarea de tipo "haz esto y listo", que no devuelve ningún dato al terminar, como pedir la lista y actualizar la pantalla. En cambio, async es para tareas que sí te van a devolver un resultado más adelante (un Deferred<T>) que recoges usando .await(); sirve muchísimo cuando necesitas varios datos independientes y quieres pedirlos todos al mismo tiempo, como el planeta y las películas de un personaje.

**3. Estimación de tiempo (300 ms por petición).**
- En secuencia: 1 (personaje) + 1 (planeta) + 4 (películas) = 6 peticiones → 6 × 300 = **~1800 ms**.
- En paralelo: primero el personaje (300 ms) y luego planeta y las 4 películas a la vez (~300 ms, lo que tarde la más lenta) → **~600 ms**.

**4. Por qué relanzar `CancellationException`.** Es la señal interna que usa Kotlin para avisarle a una tarea en segundo plano que debe detenerse. Si pongo un try/catch muy general y atrapo esa excepción sin volver a lanzarla, freno el aviso de cancelación, la tarea sigue corriendo sin sentido y encima le muestro un cartel de error falso al usuario justo cuando ya estaba saliendo de la pantalla.

**Fuentes**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

**1. `IOException` frente a `HttpException`.** IOException (como UnknownHostException o SocketTimeoutException) pasa cuando el mensaje ni siquiera logra ir y volver: no tienes wifi, se cayó la señal a mitad de camino o el servidor tardó demasiado en contestar. HttpException pasa cuando la conexión funcionó y el servidor sí te respondió, pero te dijo que algo está mal con un código de error (como el clásico 404). Si pido people/17/, sale HttpException con código 404 porque ese personaje no existe en la base de datos. Si apago los datos del celular, sale IOException.

**2. Ventaja de `Result<T>`.** En lugar de dejar que los errores exploten como excepciones que pueden tumbar toda la app si se nos olvida atraparlas, Result<T> envuelve la respuesta en una cajita segura que dice "salió bien" o "salió mal". Así, el ViewModel está obligado a revisar ambos casos de forma ordenada (usando fold), sin necesidad de llenarse de bloques try/catch ni saber qué librería de internet (Retrofit) hay por debajo.

**3. Mensajes para el usuario.**
- Sin internet: "Sin conexión. Revisa tu internet e inténtalo de nuevo."
- No encontrado (404): "No encontramos ese registro en el Holocrón."
- Error del servidor (5xx): "El servidor tuvo un problema. Inténtalo de nuevo en unos minutos."

**Fuentes**
- https://square.github.io/retrofit/
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
