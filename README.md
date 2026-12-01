# Holocrón Galáctico

App Android (Kotlin + Jetpack Compose + MVVM) que consume SWAPI para explorar personajes y películas de Star Wars.

Holocrón Galáctico es una app Android que permite explorar el universo de Star Wars consultando la API pública SWAPI. Tiene cuatro pantallas: un Home con acceso a las demás, una lista de personajes con búsqueda y paginación ("Cargar más"), un detalle de cada personaje (con su planeta natal y sus películas) y una lista de películas ordenadas por episodio. Está hecha con Kotlin, Jetpack Compose y arquitectura MVVM, y maneja los estados de carga, error (con "Reintentar") y búsqueda sin resultados.

**API usada:** `https://swapi.dev/api/`.


## Cómo ejecutar

1. Abrir la carpeta del proyecto en Android Studio y esperar el sync de Gradle.
2. Ejecutar en un emulador con API 26 o superior y con internet.

## Capturas de las 4 pantallas

| Home | Personajes |
|---|---|
| ![Home](screenshots/01_home.png) | ![Personajes](screenshots/02_personajes.png) |

| Detalle | Películas |
|---|---|
| ![Detalle](screenshots/03_detalle.png) | ![Películas](screenshots/04_peliculas.png) |

## Contrato de la API

Lo siguiente lo documenté abriendo en el navegador las URLs de `https://swapi.dev/api/` (`people/`, `people/?page=9`, `people/?search=sky`, `people/?search=xyz`, `people/1/`, `people/17/` y `films/`).

### 1. Campos de `people` y su tipo

Toda lista de SWAPI llega envuelta en la misma forma, que en mi código es `PageDto<T>`:

| Campo JSON | Tipo en el JSON | Tipo en mi código |
|---|---|---|
| `count` | número (82 personajes en total) | `Int` (en `PageDto`) |
| `next` | texto con la URL de la siguiente página, o `null` | `String?` (en `PageDto`) |
| `previous` | texto con la URL anterior, o `null` | `String?` (en `PageDto`) |
| `results` | lista de objetos | `List<T>` (en `PageDto`) |

Campos de cada personaje (`PersonajeDto` → modelo de dominio `Personaje` / `DetallePersonaje`):

| Campo JSON | Tipo en el JSON (ejemplos observados) | Tipo en mi modelo de dominio |
|---|---|---|
| `name` | `String` ("Luke Skywalker") | `String` (`nombre`) |
| `height` | `String` ("172", "167") | `Int?` (`alturaCm`) |
| `mass` | `String` ("77", "75"; en Tarkin y "1,358" en Jabba) | `Double?` (`masaKg`) |
| `birth_year` | `String` ("19BBY", "41.9BBY", "unknown" en R5-D4) | `String` (`anioNacimiento`) |
| `gender` | `String` ("male", "female", "n/a" en C-3PO y R2-D2) | `String` (`genero`) |
| `homeworld` | `String` con la URL del planeta ("https://swapi.dev/api/planets/1/") | `String` (`planetaNatal`, el **nombre** del planeta, pedido aparte a `planets/{id}/`) |
| `films` | lista de `String`, cada una una URL de película | `List<String>` (`peliculas`, los **títulos**, pedidos a `films/{id}/`) |
| `url` | `String` ("https://swapi.dev/api/people/1/") | `Int` (`id`, extraído de la URL) |

Observaciones importantes:

- **Los números llegan como texto**, incluso la altura y el peso. Por eso `PersonajeDto` declara todo como `String` y la conversión se hace en el mapper (`aIntONull()`, `aDoubleONull()` en `StarWarsMappers.kt`): `"unknown"` pasa a `null`, y `"1,358"` pasa a `1358.0` (se quita la coma antes de convertir). La UI muestra `null` como "Desconocido".
- **El JSON no trae un campo `id`.** Solo trae `url`. El id se obtiene con `idDesdeUrl()` (`".../people/1/"` → `1`).
- **Las relaciones son URLs completas**, no objetos: por eso el detalle del personaje necesita una petición para el planeta y una por película (`StarWarsRepository.obtenerDetalle`, en paralelo con `async`).
- El JSON trae más campos que no uso (`hair_color`, `skin_color`, `eye_color`, `species`, `vehicles`, `starships`, `created`, `edited`); Gson los ignora porque no están en el DTO.

### 2. Paginación: qué devuelve `people/?page=9` en `next`


Cada página trae 10 personajes y hay 82 en total, así que la página 9 es la última (trae solo 2). En mi código, `hayMas = next != null` (en `toPaginaPersonajes()`), y `PersonajesViewModel.cargarMas()` solo pide otra página si `hayMas` es `true`. Cuando `next` es `null`, el botón "Cargar más" desaparece. Así no pido páginas que no existen.

### 3. Código HTTP de `people/17/` y conclusión sobre los ids

Conclusión: los ids **no son consecutivos**, hay huecos. Por eso nunca uso la posición de la lista como id: el id sale de la `url` con `idDesdeUrl()`, y las listas usan `key = { it.id }`. Además, un 404 llega a la app como `HttpException` y `aMensajeUsuario()` lo traduce a "No encontramos ese registro en el Holocrón."

### 4. Orden de las películas

En la app las muestro de **Episodio 1 a 6**. El orden se garantiza en la capa de datos: `StarWarsRepository.obtenerPeliculas()` hace `sortedBy { it.episodio }` (el valor viene de `episode_id` del JSON). `PeliculasViewModel` y `PeliculasScreen` no reordenan nada.

### Evidencia

- `people/17/` en el navegador: ![people 17](screenshots/api_people_17.png)
- `people/?search=xyz` en el navegador ![search xyz](screenshots/api_search_xyz.png)


## Video

El video se llama: swapi
