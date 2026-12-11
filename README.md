# Proyecto Integrador - Biblioteca (Spring Boot + MySQL + Telegram Bot)

Aplicacion distribuida compuesta por tres servicios que se comunican mediante HTTP:

1. `bot-telegram/`: Bot de Telegram desarrollado en Java (ejecucion local) que consulta y registra libros y autores en el servicio principal.
2. `integr_api/`: API REST en Spring Boot conectada a MySQL con relacion 1 a muchos (`Autor -> Libros`), consultas (`GET`) publicas y operaciones de escritura (`POST`) protegidas mediante Basic Auth.
3. `servicio-auxiliar/`: API REST auxiliar en Spring Boot (sin base de datos) encargada de calcular las tarifas de multa por dia segun la seccion o genero del libro y su antiguedad.

---

## Datos del despliegue (Railway)

* **Repositorio GitHub:** `https://github.com/andre-sot/integradora-biblioteca`
* **URL Servicio Principal (`integr-api`):** `https://integr-api-production.up.railway.app`
* **URL Servicio Auxiliar (`servicio-auxiliar`):** `https://integradora-biblioteca-production.up.railway.app`
* **Username del Bot de Telegram:** `@prueba_4a_andresbot`
* **Credenciales de prueba (Basic Auth):**
  * **Usuario (`API_USER`):** `admin`
  * **Contrasena (`API_PASS`):** `1234`

---

## Tarifas de multa por seccion (`servicio-auxiliar`)

El servicio auxiliar evalua la seccion o genero del libro (sin importar mayusculas o minusculas) y determina la tarifa base diaria (`multaPorDia`):

| Seccion / Genero | Tarifa base por dia (MXN) |
| :--- | :--- |
| `Infantil` | `$3.00` |
| `Referencia` / `Ciencia` | `$15.00` |
| `Realismo` / `Novela` | `$10.00` |
| `General` (cualquier otra seccion o genero) | `$5.00` |

> **Recargo por antiguedad:** Si el libro fue publicado antes del ano `2000` (`anio < 2000`), el servicio auxiliar suma automaticamente **`$5.00` MXN** adicionales a la tarifa diaria (por ejemplo, un libro de Realismo magico de 1967 tiene una multa de `$15.00` por dia).

### Endpoint del Servicio Auxiliar

### Endpoint del Servicio Auxiliar

* `GET /api/multa?genero=Realismo%20magico&anio=1967` -> ejemplo real utilizado por la API principal; devuelve `seccion`, `dias` (por defecto `1`), `multaPorDia` y `multaTotal`.
* `GET /api/multa?seccion=Ciencia&dias=3` -> permite consultar directamente por seccion y numero de dias de atraso (todos los parametros son opcionales; si no se envian, usa `General` y `1` dia).
  
---

## Endpoints del Servicio Principal (`integr-api`)

| Metodo | Ruta | Auth | Respuestas |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/libros` | Publico | `200` lista de libros (con `multaPorDia` calculada por el servicio auxiliar) |
| `GET` | `/api/libros/{id}` | Publico | `200` libro especifico con su multa, o `404` si no existe |
| `GET` | `/api/autores` | Publico | `200` lista de autores registrados |
| `GET` | `/api/autores/{id}/libros` | Publico | `200` libros vinculados al autor indicado, o `404` si no existe |
| `POST` | `/api/libros` | Basic Auth | `201` libro creado, `400` datos incompletos, `401` sin credenciales o credenciales invalidas |
| `POST` | `/api/autores` | Basic Auth | `201` autor creado, `400` datos incompletos, `401` sin credenciales o credenciales invalidas |

> **Tolerancia a fallos:** Si el servicio auxiliar no responde o se encuentra fuera de linea, `LibroService` captura la excepcion y devuelve la informacion de los libros con `multaPorDia` en `null` sin interrumpir la disponibilidad de la API principal.

---

## Variables de entorno del Servicio Principal (Railway)

* `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` (conexion a MySQL en Railway)
* `API_USER` y `API_PASS` (credenciales de Basic Auth)
* `AUX_URL` (`https://integradora-biblioteca-production.up.railway.app`, sin `/` al final)

---

## Como correr el Bot de Telegram localmente

1. Crea o vincula tu bot con `@BotFather` en Telegram (`/newbot`) y obten el token de acceso.
2. En la raiz de la carpeta `bot-telegram/` (junto a su `pom.xml`), crea estos dos archivos locales (NO se suben a GitHub, ya estan ignorados en `.gitignore`):
   * `token.txt`: pega el token de `@BotFather` en una sola linea.
   * `credenciales.txt`: escribe `admin:1234` en una sola linea (deben coincidir con `API_USER` y `API_PASS`).
3. Verifica en `bot-telegram/src/main/java/bot/ConexionBot.java` que el username configurado sea `prueba_4a_andresbot` (sin `@`).
4. Verifica en `bot-telegram/src/main/java/bot/ClienteApi.java` que la constante `URL_BASE` apunte a `https://integr-api-production.up.railway.app`.
5. Abre el proyecto en VS Code (o cualquier IDE Java con soporte Maven) y ejecuta la clase principal `bot.Main`.

### Comandos del bot

* `menu` -> muestra la lista de comandos disponibles
* `listar` -> lista todos los libros registrados en la nube junto con su multa por dia
* `buscar <id>` -> consulta un libro especifico por su ID (ejemplo: `buscar 1`)
* `autores` -> muestra los autores registrados y los libros asociados a cada uno
* `agregar <titulo>, <genero>, <anio>, <autorId>` -> registra un nuevo libro en la base de datos usando Basic Auth (ejemplo: `agregar Rayuela, Novela, 1963, 1`)
