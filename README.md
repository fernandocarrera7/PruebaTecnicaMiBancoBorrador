# Mi Banco – Quotes API

**Stack:** Spring Boot 3 (WebFlux) · R2DBC (SQL Server) · Redis · Docker Compose  
**Extras:** API Key (`X-API-KEY`), Swagger UI, logging con `traceId` (MDC)

---

## Requisitos
- **Docker** y **Docker Compose** instalados.
- Puertos libres: `8080` (API), `1433` (SQL Server), `6379` (Redis).

## Servicios (docker-compose)
- `api`: aplicación Spring Boot (WebFlux + R2DBC).
- `sqlserver`: SQL Server 2022 (Express).
- `redis`: Redis 7 (cacheo de cotizaciones por 5 min).

Variables por defecto en `docker-compose.yml`:
```yaml
SPRING_R2DBC_URL: r2dbc:mssql://sqlserver:1433/quotesdb
SPRING_R2DBC_USERNAME: sa
SPRING_R2DBC_PASSWORD: Systemas.00
SPRING_DATA_REDIS_HOST: redis
SPRING_DATA_REDIS_PORT: 6379
SECURITY_API-KEY: super-secret-key
```

> Puedes cambiarlas directamente en `docker-compose.yml` o exportarlas como variables de entorno.

---

## 1) Levantar con Docker Compose

### macOS / Linux
```bash
docker compose up -d --build
```

### Windows (PowerShell)
```powershell
docker compose up -d --build
```

Esto construirá la imagen de la API y levantará los 3 servicios.

---

## 2) Inicializar la base de datos (solo la primera vez)

Crea la base `quotesdb` y la tabla `dbo.quotes` usando el `db.sql` del proyecto.

### macOS / Linux
```bash
# Crea la base
docker exec -it $(docker ps -qf "ancestor=mcr.microsoft.com/mssql/server:2022-latest") \
  /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P 'YourStrong!Passw0rd' -Q "CREATE DATABASE quotesdb"

# Copia y ejecuta el DDL
docker cp db.sql $(docker ps -qf "ancestor=mcr.microsoft.com/mssql/server:2022-latest"):/db.sql
docker exec -it $(docker ps -qf "ancestor=mcr.microsoft.com/mssql/server:2022-latest") \
  /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P 'YourStrong!Passw0rd' -d quotesdb -i /db.sql
```

### Windows (PowerShell)
```powershell
$cid = docker ps -qf "ancestor=mcr.microsoft.com/mssql/server:2022-latest"

# Crea la base
docker exec -it $cid /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P "YourStrong!Passw0rd" -Q "CREATE DATABASE quotesdb"

# Copia y ejecuta el DDL
docker cp db.sql $cid:/db.sql
docker exec -it $cid /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P "YourStrong!Passw0rd" -d quotesdb -i /db.sql
```

> SQL Server puede tardar ~10–20s en estar listo tras levantar los contenedores.

---

## 3) Verificar que está corriendo

### Logs de la API
```bash
docker compose logs -f api
```

### Swagger UI
- URL: `http://localhost:8080/swagger-ui.html`
- Header requerido: `X-API-KEY: super-secret-key`

---

## 4) Probar la API

### Crear cotización (POST)
```bash
curl -H "X-API-KEY: super-secret-key" -H "Content-Type: application/json" \
  -d '{"brand":"BMW","model":"X3","year":2018,"usage":"CARGA","driverAge":55}' \
  http://localhost:8080/api/v1/quotes/calculate
```

> Si repites el mismo POST dentro de 5 minutos, verás **cache HIT** en Redis (misma respuesta sin recalcular).

### Consultar por ID (GET)
```bash
curl -H "X-API-KEY: super-secret-key" \
  http://localhost:8080/api/v1/quotes/<ID_DEVUELTO_EN_POST>
```

---

## 5) Parar y limpiar

### Detener contenedores
```bash
docker compose down
```

### (Opcional) Borrar datos persistidos de SQL Server
```bash
# ⚠️ elimina el volumen con datos de SQL Server
docker volume rm $(docker volume ls -q | grep mssqldata) || true
```

---

## 6) Seguridad y configuración
- Cambia `SECURITY_API-KEY` para ambientes reales.
- Ajusta `MSSQL_SA_PASSWORD` cumpliendo políticas de complejidad de Microsoft.
- La app usa **R2DBC** para SQL Server y **Redis** reactivo para caché.
- Trazabilidad: cada request tiene `X-Trace-Id` (propio o generado) visible en logs.

---

## 7) Problemas comunes
- **Contraseña SQL Server inválida** → usa una clave fuerte (`YourStrong!Passw0rd` es ejemplo con complejidad).
- **Puertos ocupados** → cambia mapeos en `docker-compose.yml`.
- **SQL Server no listo** → espera unos segundos antes de ejecutar `sqlcmd`.
- **Conexión cifrada** → si necesitas TLS, ajusta la URL R2DBC con flags equivalentes (p.ej. `encrypt` / `trustServerCertificate`).

---

## 8) Variables opcionales (.env)
Puedes crear un `.env` y referenciarlo en `docker-compose.yml`:
```env
API_PORT=8080
REDIS_PORT=6379
MSSQL_PORT=1433
API_KEY=super-secret-key
MSSQL_SA_PASSWORD=YourStrong!Passw0rd
```

Y en `docker-compose.yml`:
```yaml
services:
  api:
    ports:
      - "${API_PORT}:8080"
    environment:
      SECURITY_API-KEY: ${API_KEY}
  sqlserver:
    ports:
      - "${MSSQL_PORT}:1433"
  redis:
    ports:
      - "${REDIS_PORT}:6379"
```

---

## 9) Notas
- El proyecto expone `createdAt` como `Instant` en UTC en el DTO, mapeado desde `LocalDateTime` en la entidad.
- Swagger UI y Postman pueden usarse para probar rápidamente los endpoints.
