# ReportaCampus - App Android

App en Kotlin + Jetpack Compose (Material 3), paquete `com.reportacampus.app`.

## Requisitos

- Android Studio (trae el JDK que necesita Gradle).
- Android SDK con **Android 15 (API 35)**. Si falta, instálalo en *Tools → SDK Manager*.
- Un emulador (*Device Manager → Create Virtual Device*) o un teléfono con depuración USB.
- La API encendida: en la raíz del repo corre `docker compose up -d`.

## Cómo abrirla

1. En Android Studio: *File → Open* y elige la carpeta `android/` (no la raíz del repo).
2. Espera a que termine el *Gradle Sync* (la primera vez descarga librerías).
3. Arriba elige el emulador y dale **Run ▶**.
4. Entra con `alumno@reportacampus.test` / `password` (o `admin@reportacampus.test` / `password`).

También se puede compilar desde la terminal, dentro de `android/`:

```
gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## A qué API se conecta

La dirección está en `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/\"")
```

- `10.0.2.2` es tu PC vista desde el emulador (`localhost` dentro del emulador es el propio emulador).
- En un teléfono real usa la IP de tu PC en la red (ej. `http://192.168.1.50:8000/`).
- Cuando la API esté en AWS, se pone la IP o dominio de EC2.

La app permite `http` (sin https) con `usesCleartextTraffic` en el `AndroidManifest.xml`.

Las fotos que manda la API vienen como `http://localhost:8000/storage/...`; la app cambia ese inicio por `BASE_URL` para que se vean en el emulador (`data/remote/PhotoUrl.kt`).

## Estructura (MVVM)

```
app/src/main/java/com/reportacampus/app/
├── ReportaCampusApp.kt      # crea Retrofit, TokenStore y repositorios una sola vez
├── MainActivity.kt
├── data/
│   ├── model/Models.kt       # clases que coinciden con el JSON de la API
│   ├── remote/               # ApiService (rutas), ApiClient (Retrofit), AuthInterceptor, errores
│   ├── local/                # TokenStore (DataStore: token, rol, nombre) y PhotoUtils
│   └── repository/           # AuthRepository y ReportRepository
├── navigation/AppNavHost.kt  # rutas entre pantallas y cambio automático login <-> lista
└── ui/
    ├── login/                # LoginScreen + LoginViewModel
    ├── register/             # RegisterScreen + RegisterViewModel
    ├── reports/              # lista con filtros
    ├── detail/               # detalle, comentarios y borrar
    ├── newreport/            # nuevo reporte con cámara o galería
    ├── components/           # colores de estado, fechas, mensajes
    └── theme/
```

## Qué hace

- **Login / Registro**: guarda el token en DataStore. Si ya hay sesión, abre directo la lista.
- **Lista**: tarjetas con foto, categoría, estado con color y fecha. Filtro por estado, switch "Mis reportes", jalar hacia abajo o botón para recargar, "Cargar más" (de 15 en 15).
- **Detalle**: foto grande, datos y comentarios. El botón de borrar solo sale si la API dice `can_delete`. Si entras como admin aparecen botones para cambiar el estado (Pendiente, En proceso, Resuelto) y al regresar la lista se recarga.
- **Nuevo reporte**: categoría desde la API, foto con la cámara o la galería. La foto se reduce a máximo 1600 px y se manda en JPEG para no pasar del límite de 5 MB.
- **Sesión**: "Cerrar sesión" llama a `/api/logout`. Si la API responde 401 (token vencido), la app borra la sesión y regresa al login sola.

## Librerías

Retrofit + Gson, OkHttp (logging), DataStore Preferences, Navigation Compose, Lifecycle ViewModel Compose, Coil y ExifInterface. Las versiones están en `gradle/libs.versions.toml`.
