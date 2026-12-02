# Product API (`product-api`)

API REST sencilla para gestionar productos con autenticación JWT, lista para ejecutarse con Docker usando **PostgreSQL** o **H2** (en memoria), según prefieras en el archivo `.env`.

## Tecnologías

- Java 21 + Spring Boot 4.2.0
- Spring Security + JWT (`jjwt`)
- Spring Data JPA + Hibernate
- PostgreSQL 16 (opcional en Docker) o H2 (embebida en memoria)
- Docker y Docker Compose

---

## 1. Instalación y ejecución con Docker

### Requisitos previos
- [Docker](https://docs.docker.com/get-docker/) y Docker Compose `v2.20` o superior (`docker compose version`).

### Paso 1: Crear el archivo `.env`
Copia el archivo de ejemplo en la raíz del proyecto:

```bash
cp .env.example .env
```

Edita `.env` y ajusta al menos:
- `DB_PROFILE`: elige `h2` (solo levanta la API) o `postgres` (levanta la API + PostgreSQL).
- `DB_PASSWORD`: contraseña para PostgreSQL (si usas `DB_PROFILE=postgres`).
- `JWT_SECRET`: clave secreta de **mínimo 32 caracteres**.

Ejemplo mínimo para arrancar rápido con H2:

```dotenv
DB_PROFILE=h2
COMPOSE_PROFILES="${DB_PROFILE}"
SPRING_PROFILES_ACTIVE="${DB_PROFILE}"

JWT_SECRET=mi_clave_secreta_super_segura_de_32_caracteres
SERVER_PORT=8080
```

### Paso 2: Levantar los contenedores

La **primera vez** (o si modificas código Java, `pom.xml`, `application*.properties` o `Dockerfile`):

```bash
docker compose up -d --build
```

Las **siguientes veces**, si solo cambiaste variables del `.env` (por ejemplo cambiar entre `h2` y `postgres`), no hace falta recompilar:

```bash
docker compose up -d
```

> Si estabas usando `postgres` y cambias a `h2`, apaga primero el contenedor de la base de datos:
> ```bash
> docker compose --profile postgres down
> docker compose up -d
> ```

### Paso 3: Comprobar que está funcionando

Abre en tu navegador o ejecuta:

```bash
curl http://localhost:8080/api/health
```

Respuesta esperada (`200 OK`, ruta pública):

```json
{
  "service": "product-api",
  "status": "UP",
  "timestamp": "2026-12-02T19:10:20Z"
}
```

### Comandos útiles de Docker

```bash
# Ver estado de los contenedores
docker compose ps

# Ver logs de la API
docker compose logs -f product-api

# Detener todo (manteniendo los datos de PostgreSQL en su volumen)
docker compose --profile postgres down
```

---

## 2. Endpoints de la API

| Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/health` | Público | Verifica que la API está activa (`UP`). |
| `POST` | `/api/auth/register` | Público | Registra un usuario (`nombre`, `email`, `password`). |
| `POST` | `/api/auth/login` | Público | Inicia sesión y devuelve el token JWT (`Bearer`). |
| `GET` | `/api/productos` | JWT | Lista todos los productos. |
| `GET` | `/api/productos/{id}` | JWT | Obtiene un producto por su ID. |
| `POST` | `/api/productos` | JWT | Crea un producto (`nombre`, `descripcion`, `precio`, `stock`). |
| `PUT` | `/api/productos/{id}` | JWT | Actualiza un producto existente. |
| `DELETE` | `/api/productos/{id}` | JWT | Elimina un producto (`204 No Content`). |

---

## 3. Cómo probar con Postman

El proyecto incluye una colección lista para probar todos los endpoints de forma automática en [`postman/product-api.postman_collection.json`](postman/product-api.postman_collection.json).

### Importar la colección
1. Abre **Postman** y haz clic en **Import**.
2. Selecciona el archivo `postman/product-api.postman_collection.json`.

### Ejecutar todas las pruebas automáticamente (recomendado)
1. En el panel izquierdo de Postman, haz clic derecho (o en los tres puntos `...`) sobre **Product API - Pruebas (Puerto 8080)**.
2. Selecciona **Run collection**.
3. Deja las peticiones seleccionadas en orden (`01` a `13`) y haz clic en **Run Product API - Pruebas (Puerto 8080)**.

La colección ejecuta automáticamente todo el flujo:
1. Verifica `/api/health` (público).
2. Comprueba que `/api/productos` sin token responde `401`.
3. Registra un usuario nuevo (genera un correo único en cada corrida para evitar conflicto `409`), prueba registro duplicado y login inválido.
4. Hace login exitoso y **guarda el JWT automáticamente** en la variable `jwtToken`.
5. Crea, valida errores (`400`), lista, consulta por ID, actualiza, elimina y verifica `404` sobre `/api/productos`.

### Si quieres probar contra AWS EC2 en lugar de `localhost`
1. Haz clic en el nombre de la colección en Postman y abre la pestaña **Variables**.
2. Cambia el **Current value** de `baseUrl` de `http://localhost:8080` a `http://TU_IP_PUBLICA_EC2:8080` y guarda.
3. Asegúrate de que el puerto `8080` esté abierto en el **Security Group** de tu instancia EC2.

---

## 4. Ejecutar pruebas automatizadas (opcional)

Si tienes Java 21 instalado en tu máquina y quieres correr las pruebas de integración con Maven:

```bash
# Linux / macOS / Git Bash
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```
