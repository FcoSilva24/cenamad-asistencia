# CENAMAD · Registro de asistencia

Aplicación Android para que el personal del **Centro Nacional para la Industria de la Madera (CENAMAD)** marque su entrada y salida con **foto y ubicación**, y para que los administradores revisen la asistencia del equipo con indicadores semanales, corrijan registros y eliminen los erróneos. Los datos se guardan en una **API REST creada en Xano** (backend en la nube con base de datos PostgreSQL).

## Contenido del repositorio

```
maderas/
├── myapp/   → App Android (Kotlin + Jetpack Compose, MVVM)
└── xano/    → Datos de ejemplo para importar en Xano (asistencia_ejemplo.csv)
```

## Funcionalidades

**Acceso**
- Un solo inicio de sesión con RUN (validado con dígito verificador) y contraseña, o con **huella**. La app reconoce el rol según el RUN.
- **Registro de cuenta**: solo si el RUT está en la lista de personal autorizado; el nombre, cargo y rol se toman de esa lista.

**Trabajador**
- Marcar **entrada** y **salida** del día: se toma una foto con la **cámara** y se guarda la **ubicación GPS**.
- Resumen semanal: horas trabajadas, días registrados y porcentaje de asistencia.
- Historial de sus registros.

**Administrador**
- Panel con las personas presentes hoy, **indicadores de la semana** (horas trabajadas, atrasos, entrada promedio) y gráfico de asistencia por día.
- **Mi jornada**: marca su propia entrada y salida, igual que un trabajador.
- Historial de todo el equipo con buscador por nombre o RUN, y opción de **eliminar** un registro.
- Registro manual para crear o corregir la asistencia de una persona.

**Jefatura** (administrador de mayor rango)
- Todo lo del administrador, más la **lista de RUTs autorizados**: agrega personas (RUN, nombre, cargo y rol) o las quita. Al quitar un RUT se elimina su cuenta; sus asistencias se conservan.

**Sin conexión**
- El historial se guarda en el teléfono con **Room**; si no hay internet se muestra la copia guardada con un aviso.

## Arquitectura (MVVM)

```
myapp/app/src/main/java/com/example/myapp/
├── model/        Datos y reglas puras: Usuario, RutAutorizado, Asistencia, AsistenciaLocal (tabla Room), Validators, Fechas, Indicadores
├── repository/   Origen de los datos: ApiService (Retrofit), ApiCliente, CuentaRepository, AsistenciaRepository,
│                 BaseDatosLocal y AsistenciaDao (Room), RecursosNativos (GPS y archivos)
├── viewmodel/    Estado de cada pantalla: Sesion, Login, Registro, Trabajador, Admin, Autorizados
├── ui/           Pantallas Compose: solo dibujan el estado del ViewModel y le avisan de las acciones
└── MainActivity  Muestra login, registro o la pantalla según el rol del usuario con sesión
```

Flujo de una acción: **UI → ViewModel → Repository → API Xano (y copia local en Room)** y la respuesta vuelve como estado observable (`mutableStateOf`) que Compose redibuja automáticamente. El repositorio devuelve `Result<T>`: éxito con el dato, o fallo con un mensaje listo para mostrar. También filtra, ordena y normaliza lo que entrega Xano.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3, ViewModel, Coroutines, Retrofit 3 + Gson, Room 2.8 (KSP) |
| API | Xano (plan gratuito): base de datos, endpoints CRUD generados y login personalizado |

## Base de datos en Xano

**Tabla `usuario`**

| Campo | Tipo |
|---|---|
| `id` | entero (automático) |
| `rut` | text |
| `nombre` | text |
| `cargo` | text |
| `rol` | enum: `TRABAJADOR`, `ADMINISTRADOR`, `JEFATURA` |
| `password` | password (Xano la guarda cifrada) |

**Tabla `rut_autorizado`** (lista que administra Jefatura)

| Campo | Tipo |
|---|---|
| `id` | entero (automático) |
| `rut` | text |
| `nombre` | text |
| `cargo` | text |
| `rol` | enum: `TRABAJADOR`, `ADMINISTRADOR`, `JEFATURA` |

**Tabla `asistencia`**

| Campo | Tipo |
|---|---|
| `id` | entero (automático) |
| `rut`, `nombre` | text (del trabajador) |
| `fecha` | text, formato `AAAA-MM-DD` |
| `entrada`, `salida` | text, formato `HH:MM` (salida vacía = jornada en curso) |
| `latitud`, `longitud` | decimal |
| `manual` | bool (true = registrado por un administrador) |

> Las columnas del RUN se llaman `rut` porque Xano no permite guardar datos desde la API en un campo llamado `run`. Al leer, `@SerializedName("rut")` en los modelos lo devuelve a la propiedad `run`.

**Base de datos local (Room)**: tabla `asistencia_local` en el archivo `cenamad.db` del teléfono, con los mismos campos que `asistencia`. Se define con `@Entity` (`AsistenciaLocal`), se consulta con `@Dao` (`AsistenciaDao`) y se crea con `@Database` (`BaseDatosLocal`).

## Endpoints de la API

| # | Método | Ruta | Origen en Xano | Uso en la app |
|---|---|---|---|---|
| 1 | POST | `/login` | Personalizado | Iniciar sesión con RUN y contraseña |
| 2 | POST | `/registro` | Personalizado | Crear cuenta si el RUT está autorizado |
| 3 | GET | `/usuario` | CRUD automático | Equipo completo (registro manual y total del equipo) |
| 4 | GET | `/usuario/{id}` | CRUD automático | Datos del usuario al entrar con huella |
| 5 | GET | `/asistencia` | CRUD automático | Historial (la app filtra por persona y ordena) |
| 6 | POST | `/asistencia` | CRUD automático | Marcar entrada / registro manual nuevo |
| 7 | PATCH | `/asistencia/{id}` | CRUD automático | Marcar salida / corregir un registro |
| 8 | DELETE | `/asistencia/{id}` | CRUD automático | Eliminar un registro (administrador) |
| 9 | GET | `/rut_autorizado` | CRUD automático | Lista de RUTs autorizados (Jefatura) |
| 10 | POST | `/rut_autorizado` | CRUD automático | Autorizar un RUT nuevo (Jefatura) |
| 11 | DELETE | `/rut_autorizado/{id}` | Personalizado | Quitar un RUT y eliminar su cuenta (Jefatura) |

La URL base del grupo de API se configura en `myapp/app/build.gradle.kts` (`API_URL`). Xano responde los errores como `{"code": "...", "message": "..."}` y la app muestra el `message`.

> El plan gratuito de Xano permite 10 solicitudes cada 20 segundos. Si se supera, la app muestra "Demasiadas solicitudes seguidas. Espera unos segundos e intenta de nuevo".

## Cambios en Xano para la versión 3

1. **Tabla `usuario`**: en la columna `run` → *Settings → View indexes*, borrar el índice de `run`; luego *Rename* a `rut` (elegir *Skip* al preguntar por referencias). En la columna `rol`, agregar el valor `JEFATURA` y dejar a `11222333-9` como `JEFATURA`.
2. **Endpoint `POST /login`**: en *Get Record* de `usuario`, cambiar el campo de búsqueda de `run` a `rut`.
3. **Tabla nueva `rut_autorizado`** con los campos de la tabla de arriba (campos de tipo texto y `rol` como enum), y cargar en ella los 5 usuarios de prueba con su rol.
4. **CRUD automático** de `rut_autorizado` en el grupo `cenamad`: dejar solo `GET /rut_autorizado` y `POST /rut_autorizado`.
5. **Endpoint `POST /registro`** (inputs `run` y `password`): buscar `run` en `rut_autorizado.rut` y detenerse con "Tu RUT no está en la lista de personal de CENAMAD" si no existe; buscar `run` en `usuario.rut` y detenerse con "Este RUT ya tiene una cuenta. Inicia sesión" si existe; *Add Record* en `usuario` con `rut`, `nombre`, `cargo` y `rol` del autorizado y la `password` del input; responder el usuario sin `password`.
6. **Endpoint `DELETE /rut_autorizado/{rut_autorizado_id}`**: obtener el autorizado, borrar el `usuario` con ese `rut` si existe y borrar el autorizado.
7. **Publish** de todos los cambios.

## Recursos nativos

| Recurso | Dónde se usa |
|---|---|
| Cámara | Foto de verificación al marcar (`JornadaPersonal` en `TrabajadorScreen.kt`, contrato `TakePicturePreview`) |
| GPS | Ubicación de la marca de entrada (`RecursosNativos.ubicacionActual`) |
| Archivos | La foto se guarda como JPEG en la memoria interna de la app (`RecursosNativos.guardarFoto`) |
| Biometría | Ingreso con huella (`Huella.kt`, `BiometricPrompt`) |

## Usuarios de prueba

| Rol | RUN | Contraseña |
|---|---|---|
| Jefatura | 11222333-9 | admin123 |
| Trabajador | 18452763-4 | maderas123 |
| Trabajador | 17654321-3 | maderas123 |
| Trabajador | 19876543-0 | maderas123 |
| Trabajador | 20123456-5 | maderas123 |

Para probar el registro: autoriza desde la pestaña **RUTs** el RUN `15123456-9` y luego usa **Crea tu cuenta** en el login.

## Cómo ejecutar

1. Configurar Xano (tablas, endpoints y usuarios de prueba) como se describe arriba. `xano/asistencia_ejemplo.csv` trae un historial de ejemplo para importar en la tabla `asistencia`.
2. Copiar la **Base URL** del grupo de API de Xano en `API_URL` de `myapp/app/build.gradle.kts` (debe terminar en `/`).
3. Abrir la carpeta `myapp/` en Android Studio y ejecutar en un emulador o teléfono (Android 7.0 o superior; la huella requiere Android 9).

## Pruebas unitarias

| Archivo | Qué prueba |
|---|---|
| `myapp/app/src/test/.../ValidatorsTest.kt` | RUN y dígito verificador, contraseña, horas, salida posterior a la entrada, fechas inexistentes y futuras |
| `myapp/app/src/test/.../FechasTest.kt` | Conversión de horas a minutos, formato de duración, día de la semana e inicio de semana |
| `myapp/app/src/test/.../IndicadoresTest.kt` | Registros de la semana, personas por día, horas trabajadas, atrasos y entrada promedio |

```bash
cd myapp && ./gradlew test
```

## Generar el APK firmado (release)

1. Android Studio → **Build → Generate Signed App Bundle or APK → APK**.
2. *Create new...* para crear la llave (`cenamad-release.jks`), guardarla dentro de `myapp/` y anotar las contraseñas.
3. Elegir la variante **release** y finalizar. El APK queda en `myapp/app/release/app-release.apk`.

Alternativa por consola: copiar `myapp/keystore.properties.ejemplo` como `myapp/keystore.properties`, completar los datos y ejecutar `./gradlew assembleRelease` (el APK queda en `myapp/app/build/outputs/apk/release/`).

La llave `.jks` y `keystore.properties` están en `.gitignore`: **no se suben al repositorio**. Guarda una copia, porque sin esa llave no se pueden publicar actualizaciones de la app.

## Versiones

| Versión | Cambios |
|---|---|
| 2.0 | Registro de entrada y salida con foto y GPS, historial, registro manual y API en Xano |
| 2.1 | Identidad visual CENAMAD y login único que reconoce el rol por RUN |
| 2.2 | El administrador marca su propia jornada; panel con indicadores semanales |
| 2.3 | Historial sin conexión con Room |
| 3.0 | Registro de cuenta con RUT autorizado y rol Jefatura que administra la lista |
| 3.1 | Colores y nombre oficiales del logo de CENAMAD |
| 3.2 | Logo oficial de CENAMAD en el login, el registro, la barra superior y el ícono de la app |

## Integrantes

- Francisco Silva
