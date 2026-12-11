# Bot de Telegram: el cliente de tu API

Este es el bot de la integradora. Es el mismo bot de los proyectos
anteriores: corre en tu computadora y responde solo mientras tu programa
esta corriendo. La diferencia es una sola: este bot no trae los datos
adentro. Cada respuesta se la pregunta a tu API, la que vas a desplegar
en Railway.

## Los archivos

| Archivo | ¿Se toca? | Que hace |
|---|---|---|
| `LogicaBot.java` | Si, este es tuyo | Los comandos de tu bot. Trae un comando resuelto como ejemplo (`listar`) y los patrones de los demas comentados. |
| `ClienteApi.java` | Solo 1 linea | Hace las peticiones HTTP a tu API (GET y POST con Basic Auth). Solo se cambia la linea de la URL de tu API. |
| `ConexionBot.java` | Solo 1 linea | Recibe los mensajes de Telegram y envia lo que devuelve tu logica. Solo se cambia la linea del nombre de tu bot. |
| `Main.java` | No | Enciende el bot. |
| `ModoConsola.java` | Para probar | Platicas con tu bot en la terminal, sin Telegram, para revisar tu logica. |
| `pom.xml` | No | Declara las librerias: la de Telegram y la de JSON. |

## Paso 1: crea tu bot con BotFather

1. En Telegram busca **@BotFather**. Ojo: que tenga la palomita azul de
   verificado, hay bots falsos con nombres parecidos.
2. Mandale `/newbot` y sigue sus preguntas: el nombre de tu bot y su
   usuario, que debe terminar en `bot`.
3. BotFather te entrega un **token**. Ese token es la contrasena de tu
   bot: no lo compartas, no lo subas a GitHub y no lo pegues en tu codigo.

## Paso 2: conecta el proyecto

1. Abre la carpeta como proyecto Maven en tu IDE y espera a que descargue
   las librerias. La primera vez puede tardar unos minutos.
2. Crea el archivo **`token.txt`** en la carpeta del proyecto (junto al
   `pom.xml`) y pega SOLO el token, una linea y nada mas. Este archivo
   nunca se sube, ya esta en `.gitignore`.
3. En **`ConexionBot.java`**, en la linea marcada, escribe el usuario de
   tu bot sin la `@`.

## Paso 3: enciendelo

1. Corre la clase **`Main`**. Debe imprimir que el bot esta encendido.
2. Escribele a tu bot desde Telegram. Escribele `hola`: te tiene que
   contestar el menu.

Para probar tu logica sin Telegram, corre **`ModoConsola`**. Ojo: en modo
consola, los comandos que consultan la API necesitan que tu API este
corriendo, si no el bot te avisa que no pudo conectar.

## Paso 4: apunta el bot a tu API

En **`ClienteApi.java`**, en la linea marcada `URL_BASE`, pon la direccion
de tu API. En local es `http://localhost:3000` (o el puerto de tu proyecto
si vas en Spring). Cuando tu API este en Railway, ahi va su URL publica.

## Paso 5: las credenciales del Basic Auth

Copia el archivo `credenciales.txt.example` y renombralo a
**`credenciales.txt`**. Adentro va una sola linea, el usuario y la
contrasena de tu API, asi:

```
usuario:contrasena
```

Tienen que ser las mismas que configuraste en tu API. Este archivo
tampoco se sube a GitHub. Sin el, los comandos de consulta funcionan,
pero el de agregar te va a regresar 401.

## Paso 6: completa LogicaBot

El comando `listar` ya esta resuelto: fijate en el patron, porque
`buscar` y `agregar` se arman igual. En los comentarios de cada metodo
vienen los pasos. Lo que tienes que ajustar a tu API son las rutas
(por ejemplo `/api/recurso`, la del ejemplo) y los nombres de los campos de tu JSON.

## Si algo no sale

- **No se encontro token.txt**: el archivo va en la carpeta del proyecto,
  junto al `pom.xml`, no dentro de `src`.
- **El bot no contesta**: revisa que el programa siga corriendo. Si
  cerraste la terminal o detuviste el programa, el bot se apaga.
- **El bot dice que no pudo conectar con la API**: tu API esta apagada o
  la URL de `ClienteApi` esta mal. Prueba primero esa URL en el navegador
  o en Postman.
- **401 al agregar**: el usuario y la contrasena de `credenciales.txt`
  no son los de tu API.
- **La descarga de Maven quedo a medias**: borra la carpeta `target` y
  vuelve a correr. Revisa tu conexion.
