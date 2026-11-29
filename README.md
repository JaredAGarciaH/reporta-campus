# ReportaCampus

ReportaCampus es una aplicación para que la comunidad del campus reporte problemas (instalaciones dañadas, fallas, limpieza, etc.) y les dé seguimiento.

Tecnologías:

- **Backend**: API REST hecha con Laravel 12.
- **App móvil**: Android con Kotlin y Jetpack Compose.
- **Nube**: despliegue en AWS.

## Estructura de carpetas

```
reporta-campus/
├── api/                 # API Laravel 12 (backend)
├── android/             # App Android (Kotlin + Jetpack Compose)
├── docker-compose.yml   # Levanta la API y la base de datos MariaDB en local
└── README.md
```

## Cómo arrancar la API en local

Necesitas tener **Docker Desktop** instalado y encendido.

1. Levanta los contenedores (la primera vez tarda unos minutos porque descarga las imágenes e instala Laravel):

   ```bash
   docker compose up -d
   ```

2. Abre http://localhost:8000 en el navegador. Debe aparecer la página de bienvenida de Laravel.

3. Para correr comandos de Laravel (artisan) dentro del contenedor:

   ```bash
   docker compose exec myapp php artisan migrate
   docker compose exec myapp php artisan route:list
   ```

4. Para ver los logs si algo no arranca:

   ```bash
   docker compose logs myapp
   ```

5. Para apagar todo:

   ```bash
   docker compose down
   ```

La base de datos es MariaDB (compatible con MySQL): base `bitnami_myapp`, usuario `bn_myapp`, sin contraseña (solo para desarrollo local). Desde tu PC (por ejemplo con HeidiSQL o DBeaver) se conecta en `localhost:3307`; usamos el 3307 para no chocar con un MySQL/XAMPP que ya use el 3306. Dentro de Docker, Laravel se conecta a `mariadb:3306`.

## API

Todas las rutas van con el prefijo `/api` y responden en JSON. Manda siempre el header `Accept: application/json`.

| Método | Ruta | Necesita token | Qué hace |
|---|---|---|---|
| POST | `/api/register` | No | Crea una cuenta de alumno y devuelve `user` y `token` |
| POST | `/api/login` | No | Inicia sesión y devuelve `user` y `token` |
| POST | `/api/logout` | Sí | Cierra la sesión (borra el token actual) |
| GET | `/api/me` | Sí | Devuelve el usuario que tiene la sesión |
| GET | `/api/reports` | Sí | Lista los reportes, los más nuevos primero, de 15 en 15 |
| POST | `/api/reports` | Sí | Crea un reporte (form-data, la foto es opcional) |
| GET | `/api/reports/{id}` | Sí | Detalle de un reporte con sus comentarios |
| DELETE | `/api/reports/{id}` | Sí | Borra un reporte y su foto (solo el autor o un admin) |
| PATCH | `/api/reports/{id}/status` | Sí | Cambia el estado: `pendiente`, `en_proceso` o `resuelto` (solo admin) |
| GET | `/api/categories` | Sí | Lista las categorías ordenadas por nombre |
| GET | `/api/reports/{id}/comments` | Sí | Comentarios de un reporte, los más antiguos primero |
| POST | `/api/reports/{id}/comments` | Sí | Agrega un comentario (`body`, máximo 1000 caracteres) |
| DELETE | `/api/comments/{id}` | Sí | Borra un comentario (solo el autor o un admin) |

El token se manda en el header `Authorization: Bearer <token>`.

**Filtros de `GET /api/reports`** (opcionales y se pueden combinar): `?status=pendiente|en_proceso|resuelto`, `?category_id=1`, `?mine=1` (solo tus reportes) y `?page=2` para la siguiente página.

**Crear un reporte** (`multipart/form-data`): `title`, `description`, `category_id`, `location` (opcional) y `photo` (opcional, imagen de máximo 5 MB). El reporte siempre empieza como `pendiente`.

**Permisos para la app:** cada reporte y cada comentario trae `can_delete` (`true` o `false`) para saber si mostrar el botón de borrar, y `/api/me` trae el `role` (`alumno` o `admin`) para saber si mostrar el cambio de estado.

**Errores:** siempre salen en JSON con un `message` en español: 401 (no has iniciado sesión), 403 (no tienes permiso), 404 (no existe) y 422 (datos inválidos, con el detalle en `errors`).

**Fotos:** se guardan en el disco que diga la variable `REPORTS_DISK` del `.env`. En local es `public` (carpeta `api/storage/app/public/reports`) y en la nube se puede cambiar a `s3` sin tocar el código. Si la foto no se ve, corre `docker compose exec myapp php artisan storage:link`.

Usuarios de prueba (se crean con `docker compose exec myapp php artisan migrate:fresh --seed`):

- Admin: `admin@reportacampus.test` / `password`
- Alumno: `alumno@reportacampus.test` / `password`

En `docs/postman/` está la colección de Postman con estas peticiones. Al hacer Login o Register el token se guarda solo en la variable `{{token}}`.
