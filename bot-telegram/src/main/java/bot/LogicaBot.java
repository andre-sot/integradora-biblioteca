package bot;

// ============================================================
//  LogicaBot.java  ->  EL ARCHIVO DEL ALUMNO
//  Aqui va la logica de TU bot. La diferencia con otros bots:
//  este bot NO trae los datos adentro. Cada respuesta se la
//  pregunta a TU API usando ClienteApi, y el JSON que vuelve
//  se acomoda como texto para Telegram.
//
//  Ya trae UN comando resuelto como ejemplo: listar.
//  Ese ejemplo espera que tu API responda un arreglo de
//  objetos con los campos id y nombre, asi:
//
//      [ {"id": 1, "nombre": "Ejemplo"}, ... ]
//
//  Si tu API usa otros nombres de campo u otras rutas,
//  ajustas las lineas marcadas y listo.
//
//  Tu trabajo en este archivo:
//    1. Cambiar la ruta del ejemplo por la ruta de TU recurso.
//    2. Completar el comando buscar (patron marcado abajo).
//    3. Completar el comando agregar (patron marcado abajo).
//    4. Escribir el menu con TUS comandos.
// ============================================================

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("menú") || minusculas.equals("/start")) {
                return menu();
            }
            if (minusculas.equals("listar")) {
                return listar();
            }
            if (minusculas.startsWith("buscar")) {
                return buscar(texto);
            }
            if (minusculas.equals("autores")) {
                return autores();
            }
            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }
            return "No entendí. Escribe menú para ver lo que puedo hacer.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que esté en línea e inténtalo de nuevo.";
        }
    }

    // Escribe aqui TUS comandos, como los va a escribir el usuario.
    private String menu() {
        return "Hola, soy tu bot de Biblioteca. Esto puedo hacer:\n"
                + "- listar: ver todos los libros de mi API\n"
                + "- buscar 1: ver un libro por su id\n"
                + "- autores: ver los autores con sus libros\n"
                + "- agregar Título, Género, Año, AutorId: crear un libro nuevo\n"
                + "  Ejemplo: agregar Rayuela, Novela, 1963, 1";
    }

    // --------------------------------------------------------
    //  EJEMPLO RESUELTO: listar
    //  Patron: pedir el JSON con ClienteApi, recorrer el
    //  arreglo y armar el texto linea por linea.
    // --------------------------------------------------------
    private String listar() throws Exception {
        // Esta es la ruta de ejemplo que trae la API esqueleto.
        // -> AJUSTA: cuando construyas la tuya, pon aqui la ruta de TU recurso
        //    (ej. /api/libros, /api/mascotas).
        String json = api.get("/api/libros");
        if (json == null) {
            // La API respondio 404: esa ruta no existe en TU API.
            return "La API no encontró esa ruta. Revisa que la ruta de listar sea la de tu API.";
        }
        JSONArray elementos = new JSONArray(json);
        if (elementos.isEmpty()) {
            return "No hay libros registrados todavía.";
        }

        StringBuilder sb = new StringBuilder("Libros en catálogo:\n");
        for (int i = 0; i < elementos.length(); i++) {
            JSONObject e = elementos.getJSONObject(i);
            // -> AJUSTA: los campos de TU objeto
            sb.append(e.getInt("id")).append(". ")
              .append(e.getString("titulo"))
              .append(" (").append(e.getString("genero"))
              .append(", ").append(e.getInt("anioPublicacion")).append(")");

            if (e.has("multaPorDia") && !e.isNull("multaPorDia")) {
                sb.append(" | Multa/día: $").append(e.getDouble("multaPorDia"));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    // --------------------------------------------------------
    //  TU TURNO: buscar
    //  El usuario escribe: buscar 1
    //  Pasos:
    //    1. Separa el texto con split(" ") y toma el id.
    //    2. Pide api.get("/api/recurso/" + id)  (la ruta de ejemplo; ajusta a la tuya).
    //    3. Si ClienteApi devuelve null, la API respondio 404:
    //       contesta que no se encontro.
    //    4. Si hay JSON, leelo con new JSONObject(json) y
    //       arma el texto con los datos, como en listar.
    // --------------------------------------------------------
    private String buscar(String texto) throws Exception {
        String[] partes = texto.split("\\s+");
        if (partes.length < 2) {
            return "Indica el ID del libro. Ejemplo: buscar 1";
        }
        String id = partes[1].trim();
        String json = api.get("/api/libros/" + id);
        if (json == null) {
            return "No se encontró ningún libro con ID " + id + ".";
        }

        JSONObject e = new JSONObject(json);
        StringBuilder sb = new StringBuilder("Libro encontrado:\n");
        sb.append("ID: ").append(e.getInt("id")).append("\n")
          .append("Título: ").append(e.getString("titulo")).append("\n")
          .append("Género: ").append(e.getString("genero")).append("\n")
          .append("Año: ").append(e.getInt("anioPublicacion")).append("\n");

        if (e.has("multaPorDia") && !e.isNull("multaPorDia")) {
            sb.append("Multa por día: $").append(e.getDouble("multaPorDia"));
        }
        return sb.toString();
    }

    // --------------------------------------------------------
    //  COMANDO RELACION 1 A MUCHOS: autores
    //  Consulta los autores y los libros de cada uno.
    // --------------------------------------------------------
    private String autores() throws Exception {
        String json = api.get("/api/autores");
        if (json == null) {
            return "La API no encontró la ruta de autores.";
        }
        JSONArray listaAutores = new JSONArray(json);
        if (listaAutores.isEmpty()) {
            return "No hay autores registrados todavía.";
        }

        StringBuilder sb = new StringBuilder("Autores y sus libros:\n\n");
        for (int i = 0; i < listaAutores.length(); i++) {
            JSONObject autor = listaAutores.getJSONObject(i);
            int autorId = autor.getInt("id");
            String nombre = autor.getString("nombre");
            String nacionalidad = autor.optString("nacionalidad", "Sin nacionalidad");

            sb.append(autorId).append(". ").append(nombre)
              .append(" (").append(nacionalidad).append(")\n");

            String jsonLibros = api.get("/api/autores/" + autorId + "/libros");
            if (jsonLibros != null) {
                JSONArray libros = new JSONArray(jsonLibros);
                if (libros.isEmpty()) {
                    sb.append("   - Sin libros registrados\n");
                } else {
                    for (int j = 0; j < libros.length(); j++) {
                        JSONObject libro = libros.getJSONObject(j);
                        sb.append("   - ").append(libro.getString("titulo"))
                          .append(" (").append(libro.getInt("anioPublicacion")).append(")\n");
                    }
                }
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    // --------------------------------------------------------
    //  TU TURNO: agregar
    //  Define UN formato simple y escribelo en tu menu,
    //  por ejemplo:  agregar Nombre, 250, 1
    //  Pasos:
    //    1. Quita la palabra agregar y separa los datos
    //       con split(",").
    //    2. Arma el JSON con new JSONObject() y put(...)
    //       por cada campo.
    //    3. Manda api.post("/api/recurso", json.toString())
    //       (tu ruta). ClienteApi ya pone el Basic Auth solo,
    //       leyendo tu archivo credenciales.txt.
    //    4. Segun el codigo que devuelva, contesta:
    //       201 -> se creo; 401 -> credenciales malas;
    //       400 -> datos malos o incompletos.
    // --------------------------------------------------------
    private String agregar(String texto) throws Exception {
        String contenido = texto.substring(7).trim();
        String[] datos = contenido.split(",");
        if (datos.length < 4) {
            return "Formato incorrecto. Usa:\n"
                 + "agregar Título, Género, Año, AutorId\n"
                 + "Ejemplo: agregar Rayuela, Novela, 1963, 1";
        }

        String titulo = datos[0].trim();
        String genero = datos[1].trim();
        int anio;
        long autorId;
        try {
            anio = Integer.parseInt(datos[2].trim());
            autorId = Long.parseLong(datos[3].trim());
        } catch (NumberFormatException ex) {
            return "El año y el AutorId deben ser números válidos.";
        }

        JSONObject body = new JSONObject();
        body.put("titulo", titulo);
        body.put("genero", genero);
        body.put("anioPublicacion", anio);
        body.put("autorId", autorId);

        int status = api.post("/api/libros", body.toString());
        if (status == 201 || status == 200) {
            return "Libro '" + titulo + "' registrado correctamente.";
        } else if (status == 401) {
            return "Error 401: Credenciales inválidas en credenciales.txt.";
        } else if (status == 404) {
            return "Error 404: No existe un autor con ID " + autorId + ".";
        } else if (status == 400) {
            return "Error 400: Datos inválidos o incompletos.";
        } else {
            return "La API respondió con código: " + status;
        }
    }
}