# Kata 4 — Servicio web de libros con Javalin

Ingeniería del Software II · ULPGC

## Objetivo

En esta kata publico operaciones Java como un servicio web con Javalin. El dominio es un **catálogo de libros**: se pueden listar, consultar, crear y reemplazar. Las peticiones y respuestas van en JSON, que convierto con Gson, y cada error devuelve un estado HTTP y un mensaje claro.

He partido del código base del profesor, con la misma organización en `application` (dominio, puertos y casos de uso) e `infrastructure` (adaptadores). El ejemplo de Fibonacci lo he sustituido por los libros.

## Requisitos

- **JDK 21** (yo uso Temurin 21). El código base venía para Java 26 y lo dejé en 21.
- **Maven**.
- Dependencias, que Maven descarga solas:
  - `io.javalin:javalin` 7.2.4
  - `com.google.code.gson:gson` 2.15.0
  - `org.slf4j:slf4j-simple` 2.0.17 (para ver el log de Javalin)
  - `org.junit.jupiter:junit-jupiter` 5.11.4 (solo tests)

## Compilar, probar y arrancar

```bash
mvn compile          # compila
mvn test             # pasa los 23 tests
mvn -q exec:java     # arranca el servicio en http://localhost:8081
```

Para usar otro puerto: `mvn -q exec:java "-Dexec.args=9000"`. También se puede arrancar con el ▶ de `Main` en IntelliJ. Se para con el botón ■ o con `Ctrl+C`.

Los libros se guardan en memoria. Cada vez que se arranca, el servicio empieza con estos cuatro:

| id | title | author | year |
|---|---|---|---|
| 1 | Fortunata y Jacinta | Benito Pérez Galdós | 1887 |
| 2 | La Regenta | Leopoldo Alas | 1884 |
| 3 | Nada | Carmen Laforet | 1945 |
| 4 | Marianela | Benito Pérez Galdós | 1878 |

## Estructura

```
src/main/java/software/ulpgc/katas/
├── Main.java                                arranca el servicio en el puerto 8081
├── application/                             sin Javalin ni Gson
│   ├── domain/
│   │   ├── Book.java                        libro guardado (id, title, author, year)
│   │   ├── BookData.java                    datos recibidos + su validación
│   │   ├── InvalidBookException.java        datos inválidos → 400
│   │   └── BookNotFoundException.java       libro inexistente → 404
│   ├── ports/
│   │   └── BookRepository.java              dónde se guardan los libros
│   └── usecases/
│       ├── ListBooksUseCase.java
│       ├── GetBookUseCase.java
│       ├── CreateBookUseCase.java
│       └── ReplaceBookUseCase.java
└── infrastructure/
    ├── BookService.java                     registra las rutas y los errores en Javalin
    └── adapters/
        ├── InMemoryBookRepository.java      implementación del puerto en memoria
        ├── HttpJson.java                    Gson: cuerpo → BookData, respuesta → JSON
        ├── BadRequestException.java         petición mal formada → 400
        ├── EndPoint.java
        └── endpoints/                       un manejador por ruta
            ├── ListBooksEndPoint.java
            ├── GetBookEndPoint.java
            ├── CreateBookEndPoint.java
            └── ReplaceBookEndPoint.java
```

Las ideas principales:

- **Cada manejador es un adaptador de entrada.** Lee lo que necesita de la petición (ruta, query o cuerpo), llama al caso de uso y prepara la respuesta. No tiene lógica del dominio.
- **El dominio y los casos de uso no conocen Javalin ni Gson.** Por eso se prueban sin arrancar el servidor.
- **La validación está en el dominio** (`BookData.validated()`), no en el manejador. Así es la misma para el POST y para el PUT.
- **Los errores se traducen a HTTP en un solo sitio**, en `BookService`: `InvalidBookException` y `BadRequestException` → 400, `BookNotFoundException` → 404. El cuerpo siempre es `{"error": "..."}`.
- **Gson solo está en `HttpJson`.** Todas las respuestas con cuerpo llevan `Content-Type: application/json`.

## Contrato HTTP

Puerto por defecto: **8081**.

| Método | Ruta | Entrada | Éxito | Errores |
|---|---|---|---|---|
| `GET` | `/books` | query opcional `author` (busca por parte del nombre, sin distinguir mayúsculas; las tildes sí cuentan) | **200** + lista | — |
| `GET` | `/books/{id}` | `id` en la ruta | **200** + libro | **400** id no numérico · **404** no existe |
| `POST` | `/books` | cuerpo JSON `{"title", "author", "year"}` | **201** + libro creado y cabecera `Location` | **400** datos inválidos o JSON mal formado |
| `PUT` | `/books/{id}` | `id` en la ruta + cuerpo JSON como en el POST | **200** + libro reemplazado | **400** · **404** no existe |

Reglas de validación del cuerpo:

- `title` y `author` son obligatorios y no pueden estar vacíos. Se les quitan los espacios de los extremos.
- `year` es obligatorio y tiene que estar entre 1450 y el año actual. Si no, el mensaje dice qué valor llegó, por ejemplo `El año debe estar entre 1450 y 2026 (se recibió 3000)`.
- Los mensajes de error están en español.

## Ejemplos

Con el servicio arrancado, en **PowerShell** desde la carpeta del proyecto. Uso `curl.exe` y no `curl`, porque en PowerShell `curl` es otro comando. Los cuerpos JSON están en `examples/` para no tener problemas con las comillas.

**Listar**
```powershell
curl.exe -i http://localhost:8081/books
```
```
HTTP/1.1 200 OK
Content-Type: application/json

[{"id":1,"title":"Fortunata y Jacinta","author":"Benito Pérez Galdós","year":1887},{"id":2,"title":"La Regenta","author":"Leopoldo Alas","year":1884},{"id":3,"title":"Nada","author":"Carmen Laforet","year":1945},{"id":4,"title":"Marianela","author":"Benito Pérez Galdós","year":1878}]
```

**Filtrar por autor**
```powershell
curl.exe "http://localhost:8081/books?author=benito"
```
```
[{"id":1,"title":"Fortunata y Jacinta","author":"Benito Pérez Galdós","year":1887},{"id":4,"title":"Marianela","author":"Benito Pérez Galdós","year":1878}]
```

**Consultar uno**
```powershell
curl.exe -i http://localhost:8081/books/3
```
```
HTTP/1.1 200 OK
{"id":3,"title":"Nada","author":"Carmen Laforet","year":1945}
```

**Crear** (`examples/new-book.json`: `{"title": "Tirano Banderas", "author": "Ramón del Valle-Inclán", "year": 1926}`)
```powershell
curl.exe -i -X POST http://localhost:8081/books -H "Content-Type: application/json" --data "@examples/new-book.json"
```
```
HTTP/1.1 201 Created
Location: /books/5
{"id":5,"title":"Tirano Banderas","author":"Ramón del Valle-Inclán","year":1926}
```
Después, `curl.exe http://localhost:8081/books/5` devuelve ese mismo libro: el cambio se ha guardado.

**Reemplazar** (`examples/replace-book.json` añade el seudónimo «Clarín» al autor de *La Regenta*)
```powershell
curl.exe -i -X PUT http://localhost:8081/books/2 -H "Content-Type: application/json" --data "@examples/replace-book.json"
```
```
HTTP/1.1 200 OK
{"id":2,"title":"La Regenta","author":"Leopoldo Alas \"Clarín\"","year":1884}
```

### Peticiones inválidas

| Petición | Respuesta |
|---|---|
| `curl.exe -i http://localhost:8081/books/99` | **404** `{"error":"No existe ningún libro con id 99"}` |
| `curl.exe -i http://localhost:8081/books/abc` | **400** `{"error":"El id del libro debe ser un número entero: abc"}` |
| `curl.exe -i -X POST http://localhost:8081/books -H "Content-Type: application/json" --data "@examples/invalid-book.json"` (título vacío) | **400** `{"error":"El título es obligatorio"}` |
| `curl.exe -i -X POST http://localhost:8081/books --data "@examples/broken.json"` (JSON cortado) | **400** `{"error":"El cuerpo de la petición no es un JSON válido"}` |
| `curl.exe -i -X PUT http://localhost:8081/books/99 -H "Content-Type: application/json" --data "@examples/replace-book.json"` | **404** `{"error":"No existe ningún libro con id 99"}` |

## Verificación

### Tests automáticos (`mvn test`)

| Clase | Qué comprueba | Servidor |
|---|---|---|
| `BookDataTest` (5) | validación: título, autor y año obligatorios, rango del año, recorte de espacios | no |
| `BookUseCasesTest` (8) | cada caso de uso: listar, filtrar, consultar, crear, reemplazar, libro inexistente y datos inválidos (sin guardar nada) | no |
| `BookServiceTest` (10) | arranca Javalin en un puerto libre y hace peticiones HTTP reales: estado, `Content-Type`, cuerpo JSON, `Location`, y que el POST y el PUT cambian los datos | sí |

Resultado: `Tests run: 23, Failures: 0, Errors: 0`.

### Prueba manual

He arrancado el servicio y he lanzado todas las peticiones de la sección de ejemplos con `curl.exe`. Las respuestas son las que aparecen arriba, también las de las peticiones inválidas.

## Repeticiones

| Rep | Fecha | Tiempo | Qué hice |
|---|---|---|---|
| 1 | 16/12/2026 | ~5 min | Servicio completo: dominio, 4 casos de uso, repositorio en memoria, 4 rutas y errores 400/404 |
| 2 | 16/12/2026 | ~5 min | **Cambio de datos de ejemplo:** cuatro libros nuevos, dos de Galdós para que el filtro por autor devuelva varios. Adapté los cuerpos de `examples/` y volví a probar todas las peticiones |
| 3 | 16/12/2026 | ~5 min | **Cambio de mensajes de validación:** pasé todos los mensajes de error a español, y el del año ahora dice qué valor llegó. Actualicé los tests que comprobaban esos textos |

En las tres repeticiones mantuve el mismo dominio, las mismas cuatro operaciones y la misma separación entre dominio, casos de uso y adaptadores. La primera fue la que más trabajo tuvo, porque tuve que montar las rutas de Javalin y los errores. En las otras dos solo cambiaron los datos y los mensajes, y gracias a los tests pude comprobar enseguida que no se rompía nada.

## Vídeo

El vídeo lo subiré a YouTube cuando lo grabe y lo enlazaré aquí.
