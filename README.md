# Innovatech Chile — Backend API (marca Lumina Retail)

## Contexto del caso

**Innovatech Chile**, **etapa 2**: desplegar la aplicación de **una marca** sobre la **infraestructura de la Evaluación Parcial N° 1**. Este repositorio es la **API Spring Boot** asociada a la marca de ejemplo **Lumina Retail** (cámbiala si tu curso nombra otra).

La API expone salud y KPI de demostración para la defensa; la persistencia real va en **MySQL 8** con volumen Docker (coherente con “datos que no se pierdan al reiniciar el contenedor”).

> Cruza los **requerimientos técnicos** del PDF del curso con: Dockerfile multi-stage, `docker-compose`, ECR, GitHub Actions (rama `deploy`), EC2 y security groups descritos en tu infra EP1.

**Stack:** Spring Boot 3.3 (Java 21) + JDBC + MySQL 8.

- `GET /api/health` — estado del servicio y comprobación `SELECT 1` en la BD.
- `GET /api/indicadores` — lista de KPI de ejemplo (tabla `indicador` creada y sembrada al arrancar si está vacía).

## Qué hace este paso

1. **`pom.xml`**: dependencias `web`, `jdbc`, driver **MySQL**.
2. **`Dockerfile`**: etapa **Maven** compila el JAR; etapa **JRE 21 Alpine** solo ejecuta `java -jar`.
3. **`docker-compose.yml`**: servicio **MySQL** con volumen **`mysql-data`** (persistencia) + **backend** que espera a MySQL sano (`healthcheck`).
4. **GitHub Actions**: en rama **`deploy`**, ejecuta **`mvn test`**, construye la imagen y la sube a **ECR**.

## Variables de entorno

Copia `.env.example` a **`.env`** (no lo subas a Git):

```text
MYSQL_ROOT_PASSWORD=tu_clave
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=tu_clave
```

La contraseña de Spring debe coincidir con la de root de MySQL si usas el usuario `root`.

`SPRING_DATASOURCE_URL` en compose está fijada a `jdbc:mysql://mysql:3306/evadb` (hostname del servicio Docker).

## Local con Docker

```powershell
Copy-Item .env.example .env
# Edita .env con contraseñas reales

docker compose up -d --build
```

Prueba:

```powershell
curl http://localhost:8080/api/health
```

## Local sin Docker (solo JVM)

Necesitas MySQL escuchando en `localhost:3306` y base `evadb`, o ajusta `SPRING_DATASOURCE_URL` en `.env`.

```powershell
mvn spring-boot:run
```

## CI/CD — GitHub Actions

Archivo: `.github/workflows/cicd-backend.yml`

- Push a **`deploy`** → tests Maven → build Docker → push **`backend:v1.0.<run>`** y **`latest`**.

### Secretos

Misma tabla que el frontend: `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION`, `ECR_REGISTRY`.

Repositorio ECR recomendado: **`backend`**.

## ECR + EC2 (subnet privada)

1. Security group del backend: **8080** solo desde el SG (o IP) del **frontend**.
2. MySQL en otra instancia o en la misma compose en la EC2 de datos: **3306** solo desde el backend.

Ejemplo de arranque en EC2 (tras login ECR), usando imagen publicada:

```bash
docker pull <ECR_REGISTRY>/backend:latest
docker run -d --name backend -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://<IP_MYSQL>:3306/evadb \
  -e SPRING_DATASOURCE_USERNAME=... \
  -e SPRING_DATASOURCE_PASSWORD=... \
  <ECR_REGISTRY>/backend:latest
```

*(En el laboratorio del curso, el despliegue remoto lo hace el workflow vía **SSM**; aquí dejamos el comando explícito para que entiendas el paso manual.)*

## Persistencia

El volumen Docker **`mysql-data`** mapea `/var/lib/mysql` del contenedor MySQL: los datos sobreviven a `docker compose down` (sin `-v`).

## Troubleshooting

| Problema | Qué revisar |
|----------|-------------|
| Backend reinicia en bucle | MySQL aún no listo: revisa `depends_on` + healthcheck; credenciales en `.env`. |
| `Access denied for user` | `SPRING_DATASOURCE_PASSWORD` vs `MYSQL_ROOT_PASSWORD`. |
| Pipeline falla en `mvn test` | Logs del job; dependencias o versión de Java (21). |
