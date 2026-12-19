# Inventory Docker App

A Spring Boot REST API (with a small web page) for managing products, running in Docker
containers together with a MySQL database using **docker compose**.

## Task steps implemented
1. `docker-compose.yml` defines the `app` and `mysql` services (plus a `Dockerfile` for the app)
2. DB connection is configured through environment variables (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`)
3. Run with `docker compose up` and verify the app works
4. Commands to stop and clean up containers are documented below

## Tech stack
Java 17, Spring Boot 3.3, Spring Data JPA (Hibernate), MySQL 8, Spring Actuator, Docker, Docker Compose

## 1. Configure credentials (optional)
```bash
cp .env.example .env        # Windows: copy .env.example .env
# edit .env and set your own passwords
```
If you skip this, demo defaults from `docker-compose.yml` are used.

## 2. Build and run
```bash
docker compose up --build -d
```
(Older Docker: `docker-compose up --build -d`)

## 3. Verify
```bash
docker compose ps                    # mysql -> healthy, app -> running
docker compose logs -f app           # wait for "Started InventoryApplication"
curl http://localhost:8080/actuator/health      # {"status":"UP"}
curl http://localhost:8080/api/products         # sample products as JSON
```
Open http://localhost:8080 in the browser to add and delete products.

REST API:
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

Example:
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Webcam","category":"Electronics","quantity":15,"price":1999}'
```
Check the data inside MySQL:
```bash
docker exec -it inventory-mysql mysql -uinventory_user -p inventorydb -e "SELECT * FROM products;"
```
(default password `inventory_pass`; MySQL is also reachable from the host on port 3308)

**Data survives restarts** because MySQL stores its files in the `inventory_db_data` volume.

## 4. Stop and clean up
```bash
docker compose stop                      # stop containers (keep containers + data)
docker compose start                     # start them again
docker compose down                      # remove containers and network, KEEP the data volume
docker compose down -v                   # remove containers, network AND the MySQL data (fresh start)
docker compose down -v --rmi local       # additionally remove the image built for the app
docker system prune                      # optional: clear unused Docker leftovers
```

## Environment variables
| Variable | Purpose | Default |
|----------|---------|---------|
| `DB_ROOT_PASSWORD` | MySQL root password | `rootpass` |
| `DB_NAME` | Database name | `inventorydb` |
| `DB_USER` | App database user | `inventory_user` |
| `DB_PASSWORD` | App database password | `inventory_pass` |
| `DB_HOST` / `DB_PORT` | Where the app finds MySQL (set by compose to `mysql` / `3306`) | `localhost` / `3306` |

## Troubleshooting
- **Port already in use:** change the left side of `"8080:8080"` or `"3308:3306"` in `docker-compose.yml`.
- **MySQL login fails after changing passwords:** the old volume keeps the old password. Run `docker compose down -v`, then start again.
- **App keeps restarting:** run `docker compose logs app`.

## Run without Docker (optional)
Needs a local MySQL. Set `DB_USER`/`DB_PASSWORD` if they are not `root`/`root`, then:
```bash
mvn spring-boot:run
```
