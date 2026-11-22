# CENAMAD · Registro de asistencia

Aplicación Android para que los trabajadores del **Centro Nacional de Maderas (CENAMAD)** marquen su entrada y salida con **foto y ubicación**, y para que la jefatura revise la asistencia del equipo, corrija registros y elimine los erróneos. Los datos se guardan en una **API REST creada en Xano** (backend en la nube con base de datos PostgreSQL).

## Contenido del repositorio

```
maderas/
├── myapp/   → App Android (Kotlin + Jetpack Compose, MVVM)
└── xano/    → Datos de ejemplo para importar en Xano (asistencia_ejemplo.csv)
```

## Funcionalidades

**Trabajador**
- Inicio de sesión con RUN (validado con dígito verificador) y contraseña, o con **huella**.
- Marcar **entrada** y **salida** del día: se toma una foto con la **cámara** y se guarda la **ubicación GPS**.
- Resumen semanal: horas trabajadas, días registrados y porcentaje de asistencia.
- Historial de sus registros.

**Administrador**
- Panel con las personas presentes hoy y los últimos movimientos.
- Historial de todo el equipo con buscador por nombre o RUN, y opción de **eliminar** un registro.
- Registro manual para crear o corregir la asistencia de un trabajador.

## Arquitectura (MVVM)

```
myapp/app/src/main/java/com/example/myapp/
├── model/        Datos y reglas puras: Usuario, Asistencia, Validators, Fechas, peticiones a la API
├── repository/   Origen de los datos: ApiService (Retrofit), ApiCliente, AsistenciaRepository, RecursosNativos (GPS y archivos)
├── viewmodel/    Estado de cada pantalla y lógica de presentación: Login, Trabajador, Admin, Sesion
├── ui/           Pantallas Compose: solo dibujan el estado del ViewModel y le avisan de las acciones
└── MainActivity  Muestra el login o la pantalla según el rol del usuario con sesión
```

Flujo de una acción: **UI → ViewModel → Repository → API Xano** y la respuesta vuelve como estado observable (`mutableStateOf`) que Compose redibuja automáticamente. El repositorio devuelve `Result<T>`: éxito con el dato, o fallo con un mensaje listo para mostrar. También filtra, ordena y normaliza lo que entrega Xano.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3, ViewModel, Coroutines, Retrofit 3 + Gson |
| API | Xano (plan gratuito): base de datos, endpoints CRUD generados y login personalizado |

## Base de datos en Xano

**Tabla `usuario`**

| Campo | Tipo |
|---|---|
| `id` | entero (automático) |
| `run` | text |
| `nombre` | text |
| `cargo` | text |
| `rol` | enum: `TRABAJADOR`, `ADMINISTRADOR` |
| `password` | password (Xano la guarda cifrada) |

**Tabla `asistencia`**

| Campo | Tipo |
|---|---|
| `id` | entero (automático) |
| `rut`, `nombre` | text (del trabajador) |
| `fecha` | text, formato `AAAA-MM-DD` |
| `entrada`, `salida` | text, formato `HH:MM` (salida vacía = jornada en curso) |
| `latitud`, `longitud` | decimal |
| `manual` | bool (true = registrado por un administrador) |

> La columna del RUN en `asistencia` se llama `rut` porque Xano no permite guardar datos desde la API en un campo llamado `run`. La app sigue enviando el input `run` y el endpoint lo guarda en `rut`; al leer, `@SerializedName("rut")` en `Asistencia` lo devuelve a la propiedad `run`.

## Endpoints de la API

| # | Método | Ruta | Origen en Xano | Uso en la app |
|---|---|---|---|---|
| 1 | POST | `/login` | Personalizado | Iniciar sesión con RUN y contraseña |
| 2 | GET | `/usuario` | CRUD automático | Lista de trabajadores (registro manual y total del equipo) |
| 3 | GET | `/usuario/{id}` | CRUD automático | Datos del usuario al entrar con huella |
| 4 | GET | `/asistencia` | CRUD automático | Historial (la app filtra por trabajador y ordena) |
| 5 | POST | `/asistencia` | CRUD automático | Marcar entrada / registro manual nuevo |
| 6 | PATCH | `/asistencia/{id}` | CRUD automático | Marcar salida / corregir un registro |
| 7 | DELETE | `/asistencia/{id}` | CRUD automático | Eliminar un registro (administrador) |

La URL base del grupo de API se configura en `myapp/app/build.gradle.kts` (`API_URL`). Xano responde los errores como `{"code": "...", "message": "..."}` y la app muestra el `message`.

> El plan gratuito de Xano permite 10 solicitudes cada 20 segundos. Si se supera, la app muestra "Demasiadas solicitudes seguidas. Espera unos segundos e intenta de nuevo".

## Recursos nativos

| Recurso | Dónde se usa |
|---|---|
| Cámara | Foto de verificación al marcar (`TrabajadorScreen`, contrato `TakePicturePreview`) |
| GPS | Ubicación de la marca de entrada (`RecursosNativos.ubicacionActual`) |
| Archivos | La foto se guarda como JPEG en la memoria interna de la app (`RecursosNativos.guardarFoto`) |
| Biometría | Ingreso con huella (`Huella.kt`, `BiometricPrompt`) |

## Usuarios de prueba

| Rol | RUN | Contraseña |
|---|---|---|
| Administrador | 11222333-9 | admin123 |
| Trabajador | 18452763-4 | maderas123 |
| Trabajador | 17654321-3 | maderas123 |
| Trabajador | 19876543-0 | maderas123 |
| Trabajador | 20123456-5 | maderas123 |

## Cómo ejecutar

1. Configurar Xano (tablas, endpoints y usuarios de prueba) como se describe arriba. `xano/asistencia_ejemplo.csv` trae un historial de ejemplo para importar en la tabla `asistencia`.
2. Copiar la **Base URL** del grupo de API de Xano en `API_URL` de `myapp/app/build.gradle.kts` (debe terminar en `/`).
3. Abrir la carpeta `myapp/` en Android Studio y ejecutar en un emulador o teléfono (Android 7.0 o superior; la huella requiere Android 9).

## Pruebas unitarias

| Archivo | Qué prueba |
|---|---|
| `myapp/app/src/test/.../ValidatorsTest.kt` | RUN y dígito verificador, contraseña, horas, salida posterior a la entrada, fechas inexistentes y futuras |
| `myapp/app/src/test/.../FechasTest.kt` | Conversión de horas a minutos, formato de duración, día de la semana e inicio de semana |

```bash
cd myapp && ./gradlew test
```

## Generar el APK firmado (release)

1. Android Studio → **Build → Generate Signed App Bundle or APK → APK**.
2. *Create new...* para crear la llave (`cenamad-release.jks`), guardarla dentro de `myapp/` y anotar las contraseñas.
3. Elegir la variante **release** y finalizar. El APK queda en `myapp/app/release/app-release.apk`.

Alternativa por consola: copiar `myapp/keystore.properties.ejemplo` como `myapp/keystore.properties`, completar los datos y ejecutar `./gradlew assembleRelease` (el APK queda en `myapp/app/build/outputs/apk/release/`).

La llave `.jks` y `keystore.properties` están en `.gitignore`: **no se suben al repositorio**. Guarda una copia, porque sin esa llave no se pueden publicar actualizaciones de la app.

## Integrantes

- Francisco Silva
