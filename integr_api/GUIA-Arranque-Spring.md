# Guia de arranque: tu API principal en Spring Boot

Esta es la ruta que ya conoces: es el mismo patron de la Unidad 2
(Controller -> Service -> Repository -> MySQL -> Railway). Lo nuevo de la
integradora son dos piezas: el Basic Auth acotado y la llamada a tu
servicio auxiliar. Hazlo en este orden.

## 1. Crea el proyecto

En Spring Initializr (o desde tu IDE), con estas dependencias:

- Spring Web
- Spring Data JPA
- MySQL Driver
- Spring Security
- Validation

Java 17 y Maven, como siempre.

## 2. Configura la conexion (application.properties)

Los valores reales van en variables de entorno, nunca escritos en el
codigo. En Railway se ponen en la pestana Variables de tu servicio,
referenciando las del MySQL que ya sabes crear.

```properties
spring.datasource.url=jdbc:mysql://${DB_HOST}:${DB_PORT:3306}/${DB_NAME}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASS}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=${PORT:8080}
```

Ojo con la ultima linea: Railway asigna el puerto en la variable PORT.
Sin esa linea tu servicio arranca en el 8080 y Railway no lo encuentra.

## 3. Tus dos entidades y la relacion 1 a muchos

Una entidad padre y una hija, como Categoria y Producto en la Unidad 2:

```java
// En la entidad HIJA (la que lleva la llave foranea)
@ManyToOne
@JoinColumn(name = "categoria_id")
private Categoria categoria;
```

```java
// En la entidad PADRE
@OneToMany(mappedBy = "categoria")
private List<Producto> productos;
```

Acuérdate del problema de la Unidad 2: al responder en JSON, padre e hijo
se referencian entre si y la respuesta se cicla. Se resuelve como lo
hicimos en clase: con DTO de respuesta o con @JsonIgnore en el lado que
corresponda. No respondas las entidades crudas si traen la relacion en
los dos sentidos.

## 4. Repository, Service y Controller: tu patron de siempre

El contrato que tiene que cumplir tu API es el mismo para todos:

| Endpoint | Respuestas |
|---|---|
| GET /api/tu-recurso | 200 con la lista |
| GET /api/tu-recurso/{id} | 200, o 404 si no existe |
| GET /api/padres/{id}/hijos | 200, o 404 si el padre no existe |
| POST /api/tu-recurso | 201 creado, o 400 si falta un dato (con @Valid) |

## 5. El Basic Auth acotado

Solo se protegen las escrituras. Los GET quedan publicos, como en el
mundo real: cualquiera puede consultar, pero no cualquiera puede crear.
Crea esta clase de configuracion y no le muevas nada mas:

```java
package tu.paquete.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/**").authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/**").authenticated()
                .anyRequest().permitAll()
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService users(
            @Value("${API_USER}") String user,
            @Value("${API_PASS}") String pass) {
        UserDetails u = User.withUsername(user)
                .password("{noop}" + pass)
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(u);
    }
}
```

El usuario y la contrasena salen de las variables API_USER y API_PASS.
En local las pones en tu configuracion de ejecucion; en Railway, en
Variables. No las escribas en el codigo.

Las 4 pruebas que tiene que pasar tu API: POST sin auth -> 401, POST con
clave mala -> 401, POST con clave buena -> 201, GET sin auth -> 200.

## 6. La llamada a tu servicio auxiliar

Tu servicio principal le pregunta al auxiliar por HTTP, servidor a
servidor. La URL del auxiliar va en la variable de entorno AUX_URL.
El patron es con RestTemplate:

```java
// El bean va en tu clase de configuracion (o en la clase principal)
@Bean
public RestTemplate restTemplate() {
    return new RestTemplate();
}
```

```java
// Dentro de tu Service, cuando necesites el dato del auxiliar
@Value("${AUX_URL}")
private String auxUrl;

// Ejemplo: pedir un descuento
try {
    String url = auxUrl + "/api/descuento?precio=" + producto.getPrecio()
            + "&categoria=" + producto.getCategoria().getNombre();
    Map respuesta = restTemplate.getForObject(url, Map.class);
    // usa respuesta.get("precioFinal") para completar tu DTO
} catch (Exception e) {
    // El auxiliar no respondio: tu API responde SIN ese dato.
    // Tu servicio no debe tronar por culpa del auxiliar.
}
```

Fijate en el try/catch: si el auxiliar esta apagado, tu API sigue
respondiendo, nomas sin ese dato. Asi trabajan los servicios de verdad.

## 7. Despliegue en Railway, como en la Unidad 2

1. Sube tu proyecto a GitHub, sin credenciales en el codigo.
2. En Railway: New Project -> Deploy from GitHub repo.
3. Crea el MySQL en el mismo proyecto y referencia sus variables en tu
   servicio: DB_HOST, DB_PORT, DB_NAME, DB_USER y DB_PASS.
4. Agrega API_USER, API_PASS y AUX_URL (la URL publica de tu auxiliar).
5. Genera el dominio publico en Settings -> Networking.
6. Prueba en Postman contra la URL publica: todo el contrato del punto 4
   y las 4 pruebas del punto 5.

El servicio auxiliar puede ir en el stack que quieras. El camino corto
es el arranque en Express que viene en este mismo repositorio: es un
archivo y no lleva base de datos. Despliegalo como otro servicio en el
mismo proyecto de Railway, con su propio dominio publico.
