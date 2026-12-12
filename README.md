# Roots & Beans - Backend (API REST)

API REST de la tienda Roots & Beans. La usa el frontend en React para el catálogo, el carrito, el checkout y el panel de administrador.

Hecho con **Spring Boot 3**, **Maven**, **Spring Data JPA**, **Lombok**, **SQLite** y **Spring Security con JWT**.

## Integrantes

- Carlos Salfate - backend Spring Boot (entidades, servicios, controladores y seguridad) y Git
- Vicente Quilaleo - componentes, React-Bootstrap y formularios (repo del frontend)
- Javier Vasquez - pruebas unitarias con Jest (repo del frontend) y prueba de endpoints con `api.http`

## Requisitos

- Java 17 o superior (lo probamos con **Java 21**)
- Maven (o abrir el proyecto en IntelliJ IDEA / VS Code con el Extension Pack for Java, que ya lo traen)

Si IntelliJ muestra "Project JDK is misconfigured", ir a **File > Project Structure > SDK** y elegir un JDK 21 (si no hay, **Download JDK...** > versión 21). Con las versiones más nuevas de Java (26 o 27) Lombok puede no funcionar todavía.

## Cómo levantarlo

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api`. La primera vez se crea el archivo `roots_beans.db` (SQLite) en la carpeta del proyecto y se cargan los datos iniciales: 3 categorías, 8 productos, 2 usuarios y 2 órdenes. Para volver a los datos iniciales basta con detener el backend y borrar `roots_beans.db`.

También se puede ejecutar desde el IDE con la clase `RootsAndBeansApplication`.

### Usuarios de prueba

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@duoc.cl | admin123 |
| Cliente | ana.rojas@gmail.com | cliente123 |

### Ver la base de datos

En Mac y Linux viene `sqlite3`:

```bash
sqlite3 roots_beans.db "select id, name, stock from products;"
```

También sirve la extensión **SQLite Viewer** de VS Code o el programa **DB Browser for SQLite**.

## Estructura

```
src/main/java/cl/rootsandbeans/api/
├─ controller/     reciben las peticiones HTTP y devuelven JSON
├─ service/        reglas del negocio (pago simulado, stock, validaciones extra)
├─ repository/     acceso a la base de datos con Spring Data JPA
├─ model/          entidades JPA (tablas) con Lombok
├─ dto/            datos que entran y salen de la API, con @Valid
├─ security/       creación y lectura del token JWT
├─ config/         seguridad, CORS y datos iniciales
├─ exception/      errores en formato JSON
└─ util/           validación del RUN
```

## Endpoints

| Método | Ruta | Quién puede | Qué hace |
| --- | --- | --- | --- |
| POST | /api/auth/login | todos | inicia sesión y devuelve el token |
| POST | /api/auth/register | todos | crea una cuenta de cliente |
| GET | /api/auth/me | con sesión | datos del usuario del token |
| GET | /api/products | todos | lista de productos (opcional `?categoryId=`) |
| GET | /api/products/{id} | todos | detalle de un producto |
| GET | /api/products/critical | admin | productos con stock crítico |
| POST | /api/products | admin | crea un producto |
| PUT | /api/products/{id} | admin | edita un producto |
| DELETE | /api/products/{id} | admin | elimina un producto |
| GET | /api/categories | todos | lista de categorías |
| GET | /api/categories/{id} | todos | una categoría |
| POST / PUT / DELETE | /api/categories | admin | CRUD de categorías (no borra si tiene productos) |
| GET | /api/users | admin | lista de usuarios |
| GET | /api/users/{id} | admin | un usuario |
| GET | /api/users/{id}/orders | admin | historial de compras de un usuario |
| POST / PUT / DELETE | /api/users | admin | CRUD de usuarios |
| POST | /api/orders | con sesión | checkout: crea la orden y simula el pago |
| GET | /api/orders/mine | con sesión | mis compras |
| GET | /api/orders/{id} | dueño o admin | detalle de una orden |
| GET | /api/orders | admin | todas las órdenes |

Sin token la API responde **401** y con un rol que no corresponde responde **403**.

## Reglas del negocio

- El pago es simulado: si el total pasa los $100.000 la orden queda **Rechazada** y no se descuenta stock.
- El total lo calcula el backend con los precios guardados (el de oferta si existe), no se confía en el precio que manda el navegador.
- No se puede comprar más unidades que el stock disponible.
- El RUN se valida con su dígito verificador y no se puede repetir, igual que el correo.
- Las contraseñas se guardan cifradas con BCrypt.
