# 💪 Gimnasio App

**Tu historia de transformación comienza aquí. Sube de nivel.**

Proyecto práctico de la asignatura **Aplicativos Móviles** · Primer, segundo y **tercer corte**
Desarrollado con **Kotlin**, **Jetpack Compose**, **Room**, **Retrofit**, **sensores** y **CameraX**

---

## 1. El negocio

**Nombre:** Gimnasio App

**Descripción:** Aplicación dirigida a las personas que quieren empezar su vida fitness y saludable. Ofrece rutinas enfocadas en el objetivo de cada persona, actividades y retos cortos para los días en que no hay tiempo, y ahora también herramientas para el día a día dentro del gimnasio: saber qué máquinas están ocupadas, recibir una alternativa cuando un equipo no está disponible, cronometrar el descanso entre series, fotografiar la pizarra de clases del gimnasio (zumba, cardio, etc.) para tener los horarios a la mano y elegir un snack de recuperación.

La aplicación hace que la experiencia del gimnasio sea más personal y motivante. Cada usuario inicia sesión, encuentra rutinas según su meta, entrena a su propio ritmo y guarda su propio historial.

---

## 2. Objetivo de la aplicación

Ofrecer a los usuarios del gimnasio una herramienta móvil que les permita:

- **Encontrar rápido** la rutina que necesitan, buscando por objetivo, músculo o ejercicio.
- **Seguir un plan claro**, con la rutina dividida por días y cada ejercicio explicado.
- **Mantener la constancia** con retos cortos, incluso en los días con poco tiempo.
- **Guardar sus rutinas favoritas** y su **diario de entrenamiento**, separados por usuario.
- **No perder el entrenamiento** cuando un equipo está ocupado: la app reporta la ocupación y sugiere un ejercicio alternativo.
- **Descansar bien entre series** con un temporizador que se inicia agitando el teléfono.
- **Tener a la mano los horarios de las clases** (zumba, cardio, etc.) tomándole una foto a la pizarra del gimnasio y guardándola en su diario, para no olvidarlos.
- **Recuperarse mejor** con recomendaciones de alimentos post-entreno.
- **Entrenar según cómo se sienten** ese día, con mensajes que los motivan.

**¿Por qué estas funciones?** Muchas personas dejan el gimnasio porque no saben qué entrenar, no tienen tiempo, pierden la motivación o se frustran cuando la máquina que necesitan está ocupada. Cada parte de la app responde a uno de esos problemas.

---

## 3. Novedades del tercer corte

| Requisito del corte | Cómo se cumple en la app |
|---|---|
| **API propia con CRUD remoto** | MockAPI con el recurso `ocupaciones` (reportes de máquinas ocupadas): GET, POST, PUT y DELETE con Retrofit |
| **Segunda API externa** | **Open Food Facts** (GET): recomendaciones de alimentos para la recuperación post-entreno |
| **Room con persistencia** | Usuarios, favoritos, progreso de retos y diario de entrenamiento (con la foto asociada) |
| **Inicio de sesión y multiusuario** | Login, registro y cierre de sesión con 2 usuarios de prueba; los datos personales se separan por usuario |
| **Sensor físico con propósito** | **Acelerómetro**: agitar el teléfono inicia el temporizador de descanso entre series |
| **Cámara y foto recuperable** | **CameraX**: foto de la pizarra de clases y horarios del gimnasio, asociada a un registro del diario y guardada en el dispositivo |
| **Robustez** | Estados de carga, listas vacías, errores y reintentos, validaciones, anti-duplicados, permisos y sensor no disponibles |

Las funcionalidades de los cortes anteriores (búsqueda, retos, favoritos, diario, selector de energía) se conservan y siguen funcionando.

---

## 4. Usuarios de prueba

Al abrir la app por primera vez se crean dos usuarios en Room:

| Nombre | Correo | Contraseña |
|---|---|---|
| Laura Gómez | `laura@gimnasio.com` | `1234` |
| Carlos Ruiz | `carlos@gimnasio.com` | `1234` |

También se puede crear una cuenta nueva con **¿No tienes cuenta? Regístrate**.

**Qué datos dependen del usuario activo:** favoritos, progreso de los Retos Flash y diario de entrenamiento (con sus fotos). Al cerrar sesión e ingresar con otro usuario no se muestran los datos personales del anterior.

**Qué datos son compartidos:** el estado de ocupación de las máquinas, que vive en la API y es de toda la sede. Cada reporte guarda el nombre de quien lo hizo.

---

## 5. Identidad visual

| Decisión | ¿Por qué? |
|---|---|
| Tema personalizado con Material 3 (`Color.kt`, `Theme.kt` y `Type.kt`) | Los colores y las tipografías se definen en un solo lugar y se aplican igual en toda la app. |
| Fotos a pantalla completa con un degradado oscuro en las tarjetas | Transmiten energía, y el degradado hace que el texto se lea bien sobre la imagen. |
| Bordes redondeados (`Redondeado`) | Dan un aspecto moderno y amigable, y se reutilizan en toda la app. |
| Semáforo de energía en verde, ámbar y rojo | Son colores que todos entienden: verde para ir con todo, ámbar para ir con calma y rojo para recuperarse. |
| Semáforo de ocupación (🔴 ocupada / 🟢 libre) | Mismo lenguaje de colores para saber de un vistazo el estado de una máquina. |
| Nivel, XP y racha en el perfil | El gimnasio depende de la constancia, y ver el progreso motiva a volver. |
| Emojis como íconos (🔥 ⚡ ❤️ 💪 🚦 📷) | Dan personalidad a la app sin necesitar librerías externas. |
| Scroll vertical en el Inicio y listas horizontales | Permiten mostrar mucho contenido sin llenar la pantalla. |

---

## 6. Pantallas implementadas

La navegación se hace con **Navigation Compose** (`NavController` y `NavHost`). Antes de entrar a la app se muestra el **Login**; solo con una sesión activa se carga el `NavHost`.

| # | Pantalla | Ruta | ¿Para qué sirve? |
|---|---|---|---|
| 1 | **Login / Registro** | *(previa al NavHost)* | Inicio de sesión con correo y contraseña, o creación de cuenta. Valida campos vacíos, credenciales incorrectas y correos repetidos. |
| 2 | **Inicio** | `inicio` | Pantalla principal. Muestra el saludo con el usuario activo y el botón **Cerrar sesión** (con confirmación), el buscador, el perfil con racha, los objetivos y los accesos a Favoritas, Mi diario, Ocupación, Recuperación y A tu ritmo. |
| 3 | **Rutina** | `rutina/{indice}` | Rutina semanal de un objetivo, dividida por días, con botón de favorito. |
| 4 | **Día** | `dia/{objetivo}/{dia}` | Ejercicios del día (series, repeticiones, explicación e imagen). Incluye el **temporizador de descanso** (acelerómetro) y, en cada ejercicio que usa equipo, el botón **🔴 Equipo no disponible, dame una alternativa**. |
| 5 | **Alternativa** | `alternativa` | Reporta el equipo como no disponible (POST) y sugiere un ejercicio alternativo que no esté ocupado. |
| 6 | **Ocupación en vivo** | `ocupacion` | Lista los reportes de la sede desde la API. Permite **marcar libre / ocupada** (PUT) y **eliminar** un reporte (DELETE, con confirmación). |
| 7 | **Recuperación (Nutrición)** | `nutricion` | Consulta Open Food Facts y muestra los 5 alimentos con más proteína según lo entrenado (Fuerza, Cardio, Tonificar) o una búsqueda libre. |
| 8 | **A tu ritmo** | `ritmo` | Reúne el selector de energía, las actividades suaves y los Retos Flash. |
| 9 | **Actividad** | `actividad/{indice}` | Explica una actividad (trotar, relajarse o caminar), dividida en fases con su duración y un consejo. |
| 10 | **Reto Flash** | `reto/{indice}` | Completar un reto día a día, ver el avance y reiniciarlo. |
| 11 | **Favoritos** | `favoritos` | Rutinas guardadas del usuario; permite abrirlas o quitarlas. |
| 12 | **Diario** | `diario` | Historial de entrenamientos del usuario guardados en Room, con estadísticas (sesiones, completadas, minutos), filtros por objetivo y la **foto de la pizarra de clases** de cada registro. Cada registro tiene **Completar / Pendiente**, **Editar** y **Eliminar** (con confirmación). |
| 13 | **Nuevo registro** | `diario_nuevo` | Formulario: objetivo, fecha, duración (1 a 300 min), nota y **foto de la pizarra de clases** (opcional). |
| 14 | **Editar registro** | `diario_editar/{id}` | Mismo formulario con los datos cargados; permite retomar o quitar la foto de la pizarra. |

**Cómo se navega:**

- Login → Inicio
- Inicio → Rutina → Día → Alternativa → Ocupación en vivo
- Inicio → Ocupación en vivo
- Inicio → Recuperación
- Inicio → A tu ritmo → Actividad / Reto Flash
- Inicio → Favoritos → Rutina
- Inicio → Mi diario → Nuevo registro (o Editar registro) → cámara → de vuelta al Diario

---

## 7. Funcionalidades interactivas

| # | Funcionalidad | Tipo |
|---|---|---|
| 1 | Búsqueda de rutinas en vivo | **Trabajada en clase** |
| 2 | Retos Flash con progreso y racha | **Nueva** (1.er corte), guardada en Room |
| 3 | Rutinas favoritas | **Nueva** (1.er corte), guardadas en Room |
| 4 | Diario de entrenamiento (CRUD con Room) | **Nueva** (2.º corte) |
| 5 | Inicio de sesión y multiusuario | **Nueva** (3.er corte) |
| 6 | Ocupación de máquinas y alternativas (CRUD remoto con MockAPI) | **Nueva** (3.er corte) |
| 7 | Recuperación post-entreno (Open Food Facts) | **Nueva** (3.er corte) |
| 8 | Temporizador de descanso con acelerómetro | **Nueva** (3.er corte) |
| 9 | Foto de la pizarra de clases con CameraX | **Nueva** (3.er corte) |

### Funcionalidad 1: Búsqueda de rutinas (trabajada en clase)

El usuario escribe en un `OutlinedTextField` y los resultados se filtran mientras escribe. Al presionar Enter se abre la primera rutina que coincide. El texto se guarda en un estado (`remember { mutableStateOf("") }`) y `buscarObjetivos()` (en `util/Busqueda.kt`) revisa el nombre, la descripción, los días y los ejercicios de cada objetivo.

### Funcionalidad 2: Retos Flash con progreso y racha

Hay tres retos cortos (*Activación express*, *Estiramiento salvavidas* y *Cardio relámpago*). El usuario marca cada día como completado, ve su avance, puede reiniciar el reto y consulta su racha en el perfil del Inicio. El progreso se guarda en la tabla `progreso_retos` de Room **por usuario**; `GimnasioViewModel` lo expone como `StateFlow` y las pantallas lo observan con `collectAsState()`, así que al completar un día la racha se actualiza sola. Al terminar aparece "¡Reto completado! 🏆".

### Funcionalidad 3: Rutinas favoritas

El usuario marca o desmarca una rutina con un corazón (❤️ / 🤍) desde el Inicio o desde la pantalla de la rutina. Los favoritos se guardan en la tabla `favoritos` de Room **por usuario**, se ven en una pantalla aparte y el botón del Inicio muestra cuántos hay.

### Funcionalidad 4: Diario de entrenamiento (CRUD con Room)

Permite registrar una sesión (objetivo, fecha, duración, nota y foto), consultarla, editarla, eliminarla y marcarla como completada o pendiente. El historial se puede filtrar por objetivo y las estadísticas se recalculan según el filtro. Los registros viven en `registros_entrenamiento` y cada usuario solo ve los suyos. El formulario se usa para crear y para editar; valida que se elija un objetivo, que la fecha no esté vacía y que la duración esté entre 1 y 300.

### Funcionalidad 5: Inicio de sesión y multiusuario

- Los usuarios se guardan en la tabla `usuarios` de Room (`UsuarioDao`).
- `AuthViewModel` valida los campos, autentica, registra cuentas nuevas (sin correos repetidos) y cierra sesión.
- `SesionManager` guarda el usuario activo en `SharedPreferences`, así la sesión se conserva al reabrir la app.
- `GimnasioViewModel` filtra favoritos, retos y diario con `flatMapLatest` sobre el `usuarioId` activo. Al cambiar de usuario, las listas se recargan y no queda nada del anterior.
- Se evita el doble toque en "Iniciar sesión" o "Registrarme" con una bandera de ocupado.
- Cerrar sesión pide confirmación.

### Funcionalidad 6: Ocupación de máquinas y alternativas (API propia, CRUD remoto)

**¿Qué hace?** Cuando el equipo de un ejercicio no está disponible, el usuario toca **🔴 Equipo no disponible, dame una alternativa**. La app reporta la ocupación en la sede y sugiere otro ejercicio que se pueda hacer en su lugar.

**API:** MockAPI, usada con Retrofit (`GimnasioApiService`), modelos `OcupacionDto` / `OcupacionRequest` / `AlternativaDto`, `OcupacionRepository` y `OcupacionViewModel`.

| Operación | Método | Dónde se ve en la app |
|---|---|---|
| Consultar | `GET /ocupaciones` | Pantalla **Ocupación en vivo** |
| Crear | `POST /ocupaciones` | Al tocar "Equipo no disponible" en un ejercicio |
| Actualizar | `PUT /ocupaciones/{id}` | Botón **Marcar libre / Marcar ocupada** |
| Eliminar | `DELETE /ocupaciones/{id}` | Botón **Eliminar** (con confirmación) |
| Alternativas | `GET /alternativas` | Pantalla **Alternativa** |

**Cómo se elige la alternativa:**

- Se consultan las alternativas del mismo movimiento y del mismo músculo, y se descartan las que están ocupadas.
- Solo se sugieren ejercicios del mismo músculo y que se parezcan al movimiento (por ejemplo, un peso muerto se reemplaza por otra bisagra de cadera, no por una prensa).
- Nunca se sugiere el mismo ejercicio con otro nombre (por ejemplo, "Hip thrust con mancuerna" no sugiere "Hip thrust en banco").
- Se evita repetir la misma alternativa para ejercicios distintos dentro de la sesión.

**Robustez:** MockAPI responde 404 cuando un filtro no encuentra nada, y la app lo trata como lista vacía. Hay estados de carga, error con **Reintentar** y mensaje cuando no hay alternativas libres. Los botones se bloquean mientras una acción está en curso para no enviar duplicados.

### Funcionalidad 7: Recuperación post-entreno (segunda API externa)

**¿Qué hace?** Recomienda alimentos accesibles para después de entrenar. El usuario elige qué entrenó (💪 Fuerza, 🏃 Cardio o 🔥 Tonificar) o busca un alimento (queso, huevo…). Se muestran los 5 con más proteína, con proteína, calorías y carbohidratos por cada 100 g.

**API:** [Open Food Facts](https://world.openfoodfacts.org/) (`co.openfoodfacts.org`), una API pública e independiente de MockAPI. Se consume con una consulta `GET` (`cgi/search.pl`) desde `NutricionApiService`, con `NutricionViewModel` como intermediario.

**Robustez:** indicador de carga, mensaje cuando no hay resultados, mensajes distintos para falta de conexión, tiempo de espera agotado y servicio ocupado, botón **Reintentar**, hasta 3 intentos automáticos en errores transitorios y un respaldo en memoria con los últimos resultados buenos si la API falla.

### Funcionalidad 8: Temporizador de descanso con acelerómetro (sensor)

**¿Qué hace?** En la pantalla de un día de rutina hay una tarjeta **Descanso entre series**. El usuario **agita el teléfono** y arranca una cuenta regresiva de 30, 60 o 90 segundos (a elección). Al terminar suena una alarma y el teléfono vibra.

**Por qué:** durante la serie las manos están ocupadas con pesas o máquinas, y agitar el teléfono es más rápido que buscar un botón.

**Cómo funciona:**

- `rememberSensorReading` registra el **acelerómetro** y respeta el ciclo de vida: empieza al iniciar la pantalla (`ON_START`) y se libera al detenerse (`ON_STOP`), sin dejar el sensor encendido.
- `DetectorAgitacion` calcula la magnitud de la aceleración y detecta una agitación cuando se aleja de la gravedad más de un umbral al menos dos veces en un segundo. Un golpe suelto o caminar no la disparan.
- **Disponibilidad:** si el dispositivo no tiene acelerómetro, se muestra un aviso y el botón **Iniciar descanso** permite usar el temporizador igual.
- La cuenta regresiva usa el reloj del sistema, así no se desfasa, y se puede cancelar.
- Mientras el usuario está en la rutina, la pantalla se mantiene encendida.
- `AlertaDescanso` emite el sonido y la vibración al terminar.

### Funcionalidad 9: Foto de la pizarra de clases con la cámara

**¿Qué hace?** Los gimnasios suelen tener una pizarra con las clases del día o de la semana (zumba, cardio, etc.) y sus horarios. El usuario le toma una foto desde la app y la deja guardada en un registro de su diario, así tiene los horarios a la mano y no se le olvidan. La foto se ve en el Diario y, al tocarla, se abre completa.

**Por qué:** esos horarios cambian y normalmente solo están en la pizarra del gimnasio. Con la foto, el usuario los consulta desde su celular cuando quiera, incluso sin estar en el gimnasio.

**Cómo funciona:**

- Se usa **CameraX** (`CapturaFotoPizarra`), con vista previa y botón **📷 Tomar foto**.
- La foto se guarda en el almacenamiento interno de la app (`filesDir/fotos_rutina`). En Room (`registros_entrenamiento.fotoArchivo`) solo se guarda el **nombre del archivo**. Por eso la foto se conserva al cerrar y reabrir la app y no requiere permiso de almacenamiento.
- Se actualizó la base de datos a la versión 3 con una **migración** que agrega la columna sin borrar los registros existentes.
- Se puede **retomar** (por ejemplo, cuando cambian los horarios) o **quitar** la foto. Si se cancela o se reemplaza, el archivo sobrante se borra para no dejar fotos huérfanas. Al eliminar un registro también se elimina su foto.
- `FotosRutina` carga la imagen reducida (para no gastar memoria) y corrige su rotación.
- Funciona en vertical y en horizontal: en horizontal la vista previa queda a la izquierda y los botones a la derecha, lo que ayuda a fotografiar pizarras anchas.

**Permisos y errores:** se solicita el permiso de cámara; si se deniega, se muestra un mensaje con **Reintentar** y **Abrir ajustes de la app**. También se manejan dispositivos sin cámara, errores al iniciar la cámara, errores al guardar y archivos de foto que ya no existen.

### Extra: Selector de energía con mensaje motivacional

El usuario elige cómo se siente hoy (😄 Con energía, 😐 Normal o 😴 Sin energía). La tarjeta elegida se resalta y aparece un mensaje motivacional distinto para cada estado. Ahora vive en la pantalla **A tu ritmo**.

---

## 8. Cómo cumple la app los requisitos técnicos

| Requisito | Dónde está en el código |
|---|---|
| API propia, CRUD remoto | `data/remote/GimnasioApiService.kt`, `GimnasioDtos.kt`, `RetrofitClient.kt`, `data/OcupacionRepository.kt`, `viewmodel/OcupacionViewModel.kt`, `ui/screens/OcupacionScreen.kt` y `AlternativaScreen.kt` |
| Segunda API externa | `data/remote/NutricionApiService.kt`, `viewmodel/NutricionViewModel.kt`, `ui/screens/NutricionScreen.kt` |
| Room | `data/Entidades.kt`, `Daos.kt`, `GimnasioDatabase.kt`, `GimnasioRepository.kt` |
| Login y multiusuario | `viewmodel/AuthViewModel.kt`, `data/SesionManager.kt`, `ui/screens/LoginScreen.kt` |
| Sensor | `sensors/SensorReader.kt`, `sensors/DetectorAgitacion.kt`, `ui/components/TemporizadorDescanso.kt` |
| Cámara | `camera/CapturaFotoPizarra.kt`, `util/FotosRutina.kt`, `ui/components/FotoRutina.kt` |
| Robustez | Estados de carga, vacío y error en cada pantalla; bloqueos contra doble envío en los ViewModels; ver el detalle en la sección 9 |

**Tablas de Room:**

| Tabla | Contenido | ¿Por usuario? |
|---|---|---|
| `usuarios` | Nombre, correo y contraseña | — |
| `favoritos` | Índice de la rutina favorita | Sí |
| `progreso_retos` | Días completados de cada reto | Sí |
| `registros_entrenamiento` | Sesiones del diario, con el nombre del archivo de la foto | Sí |

---

## 9. Robustez

| Situación | Cómo se maneja |
|---|---|
| Carga de datos | Indicadores de carga al abrir la app, en Ocupación, Alternativa y Recuperación. |
| Listas vacías | Mensajes claros en Favoritos, Diario, Ocupación en vivo y Recuperación. |
| Errores de red | Mensajes distintos para falta de conexión, tiempo agotado y errores del servidor, con botón **Reintentar**. |
| Reintentos | Manuales en todas las consultas; automáticos (hasta 3) en Open Food Facts, con respaldo de los últimos resultados. |
| Validación de formularios | Login, registro y registro del diario (objetivo, fecha y duración de 1 a 300). |
| Envíos duplicados | Banderas de ocupado en Login/Registro, en el reporte de ocupación (`cargando`) y en las acciones de PUT y DELETE (`procesandoId`). |
| Cambio de usuario | Favoritos, retos y diario se recargan con el usuario activo; no queda información del anterior. |
| Permisos denegados | La cámara muestra el motivo, permite reintentar y abrir los ajustes de la app. |
| Sensor no disponible | Se avisa y el temporizador se puede iniciar con un botón. |
| Pantallas con cámara o sensor | El sensor se registra y libera con el ciclo de vida; la cámara se libera al salir de la pantalla. |
| Sin internet | Room, login, rutinas, retos, favoritos y diario con fotos funcionan sin conexión. Ocupación, alternativas y Recuperación muestran el error con **Reintentar**. |
| Datos que ya no existen | Si falta el archivo de una foto, se muestra un aviso en lugar de cerrar la app. |

---

## 10. Capturas de pantalla

### Inicio de sesión
![Login](capturas/login.jpeg)

### Inicio
![Inicio](capturas/capturasinicioapp.jpeg)

### Rutina
![Rutina](capturas/rutina.jpeg)

### Día con temporizador de descanso
![Temporizador](capturas/temporizador.jpeg)

### Equipo no disponible y alternativa
![Alternativa](capturas/alternativa.jpeg)

### Ocupación en vivo
![Ocupación](capturas/ocupacion.jpeg)

### Recuperación (alimentación)
![Recuperación](capturas/nutricion.jpeg)

### Favoritos
![Favoritos](capturas/favoritos.jpeg)

### Reto Flash
![Reto Flash](capturas/retoflash.jpeg)

### Diario de entrenamiento
![Diario](capturas/diario.jpeg)

### Registrar entrenamiento
![Registro](capturas/diariodeentreamienti.jpeg)

### Cámara: foto de la pizarra de clases y horarios
![Cámara](capturas/camara.jpeg)

---

## 11. Conceptos aplicados

| Concepto | Dónde se usa |
|---|---|
| Layouts (`Column`, `Row`, `Box`) | En todas las pantallas; la cámara cambia de `Column` a `Row` según la orientación. |
| Modificadores | `fillMaxWidth`, `padding`, `clip`, `weight`, `clickable`, `background`, `verticalScroll`. |
| Componentes Material 3 | `Card`, `Button`, `OutlinedTextField`, `AlertDialog`, `FilterChip`, `LinearProgressIndicator`, `CircularProgressIndicator`. |
| Listas dinámicas | `LazyRow` y `LazyColumn`, generadas a partir de colecciones. |
| `data class` | Modelos del dominio, entidades de Room y DTOs de las APIs. |
| Estado | `remember`, `rememberSaveable`, `mutableStateOf`; `StateFlow` + `collectAsState()` para los datos del ViewModel. |
| Navigation Compose | `NavHost`, `composable`, `navArgument` y `navigate`. |
| Room | `@Entity`, `@Dao`, `@Database`, `Flow` y migraciones. |
| Retrofit | Interfaces con `@GET`, `@POST`, `@PUT`, `@DELETE`, `@Query` y `@Body`, con convertidor Gson. |
| Corrutinas | `viewModelScope.launch`, `suspend`, `flatMapLatest` y manejo de `CancellationException`. |
| Sensores | `SensorManager`, `SensorEventListener` y ciclo de vida con `DisposableEffect`. |
| CameraX | `ProcessCameraProvider`, `Preview`, `ImageCapture` y `PreviewView` con `AndroidView`. |
| MVVM + Repository | ViewModels para el estado, repositories para el acceso a datos; las pantallas solo muestran y envían eventos. |

**¿Por qué el estado está en el ViewModel?** Cuando varias pantallas necesitan los mismos datos (favoritos, retos, diario, ocupaciones), conviene tenerlos en un solo lugar que sobreviva a los cambios de pantalla. Así no hay copias que se desincronicen.

---

## 12. Estructura del proyecto

```text
GIMNASIO/
├── app/src/main/
│   ├── java/com/example/gimnasio/
│   │   ├── MainActivity.kt          # Punto de entrada: arranca el tema y la navegación
│   │   ├── camera/                  # Captura de la foto de la pizarra (CameraX)
│   │   ├── data/                    # Room (entidades, DAOs, base de datos), repositories, sesión y datos locales
│   │   │   └── remote/              # Retrofit: servicios, DTOs y clientes (MockAPI y Open Food Facts)
│   │   ├── model/                   # Modelos de datos de dominio
│   │   ├── sensors/                 # Lectura del acelerómetro y detección de agitación
│   │   ├── viewmodel/               # Auth, Gimnasio, Ocupación y Nutrición
│   │   ├── util/                    # Búsqueda, músculos/movimientos, fotos y alerta de descanso
│   │   ├── navigation/              # Rutas y navegación (AppNavegacion)
│   │   └── ui/
│   │       ├── theme/               # Colores, tipografía y tema Material 3
│   │       ├── components/          # Componentes visuales reutilizables
│   │       └── screens/             # Pantallas (una por archivo)
│   └── res/drawable/                # Imágenes de rutinas, actividades y retos
├── capturas/                        # Capturas usadas en este README
└── README.md
```

**Responsabilidades:**

- **data:** acceso a datos. Room, repositories y sesión. `data/remote` contiene todo lo de Retrofit.
- **model:** clases que describen el contenido de la app (rutinas, ejercicios, retos).
- **viewmodel:** estado de la interfaz y lógica; no sabe cómo se dibuja nada.
- **sensors / camera:** acceso al hardware, con su ciclo de vida.
- **ui:** todo lo visual; recibe datos y eventos.
- **navigation:** define las rutas entre pantallas y decide si se muestra el Login.

---

## 13. Cómo ejecutar el proyecto

**Requisitos:** Android Studio, y un emulador o un celular con Android 7.0 (API 24) o superior. Para probar el **acelerómetro** y la **cámara** se recomienda un celular real. Se necesita internet para las dos APIs.

1. Clona el repositorio:
   ```
   git clone https://github.com/elizabethtabordaDAM/GIMNASIO
   ```
2. Abre la carpeta del proyecto con Android Studio (File → Open).
3. Espera a que termine la sincronización de Gradle.
4. Elige un dispositivo: un emulador o tu celular con la depuración USB activada.
5. Pulsa el botón **Run ▶**.

Si aparece un error con las imágenes (`R.drawable...`), revisa que la carpeta se llame exactamente `drawable` y haz Build → Rebuild Project.

**Instalar sin compilar:** descarga el archivo `.apk` de la sección *Releases* del repositorio, cópialo al celular y ábrelo (puede pedir permitir la instalación de fuentes desconocidas).

---

## 14. Cómo probar el tercer corte

1. **Login:** abre la app, entra con `laura@gimnasio.com` / `1234` y comprueba el saludo "Hola, Laura". Prueba una contraseña incorrecta para ver el error.
2. **Multiusuario:** guarda una rutina como favorita y crea un registro en el diario. Toca **Cerrar sesión**, entra con `carlos@gimnasio.com` / `1234` y verifica que no aparece nada de Laura. Vuelve a entrar como Laura y comprueba que sus datos siguen ahí.
3. **Sensor:** Inicio → una rutina → un día. En **Descanso entre series**, agita el teléfono; arranca la cuenta regresiva y al terminar suenan la alarma y la vibración. Prueba los tiempos de 30, 60 y 90 s.
4. **CRUD remoto:**
    - **POST:** en un ejercicio del día, toca **🔴 Equipo no disponible, dame una alternativa**.
    - **GET:** abre **Ocupación en vivo** desde el Inicio y comprueba que aparece el reporte.
    - **PUT:** toca **Marcar libre** (y luego **Marcar ocupada**).
    - **DELETE:** toca **Eliminar** y confirma.
5. **Alternativas:** repite el reporte con dos ejercicios distintos (por ejemplo, una sentadilla y un peso muerto) y comprueba que las alternativas son diferentes y no repiten el ejercicio original.
6. **Segunda API:** Inicio → **Recuperación**. Cambia entre Fuerza, Cardio y Tonificar, y busca un alimento (por ejemplo, "huevo"). Prueba sin internet para ver el error y el botón **Reintentar**.
7. **Cámara:** Inicio → **Mi diario** → **➕ Registrar entrenamiento** → **📷 Tomar foto de la pizarra**. Acepta el permiso, fotografía la pizarra de clases (o una hoja con horarios de ejemplo), guarda el registro y comprueba que la foto aparece en el Diario. Prueba también girando el teléfono en horizontal.
8. **Permiso denegado:** niega el permiso de cámara y verifica el mensaje con **Reintentar** y **Abrir ajustes de la app**.
9. **Foto recuperable:** cierra la app por completo desde recientes, ábrela de nuevo y comprueba que la foto sigue en el registro del Diario.
10. **Diario:** edita un registro, cámbialo entre Completado y Pendiente, usa los filtros por objetivo y elimina uno confirmando el diálogo.
11. **Validaciones:** intenta guardar un registro sin objetivo o con duración 0 o mayor a 300.
12. **Persistencia:** con la app cerrada y reabierta, comprueba que la sesión, los favoritos, los retos y el diario siguen ahí.

---

## 15. Autor

**ELIZABETH TABORDA CARDONA**
Aplicativos Móviles · Universidad Tecnológica de Pereira · 2026