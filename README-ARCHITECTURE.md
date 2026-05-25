# Arquitectura del proyecto — Guía para developers TypeScript/Node.js

Este documento explica el proyecto completo: qué hace, cómo está organizado, cómo arranca, y cómo fluye una request de punta a punta. Todo comparado con TypeScript/Node.js cuando es posible.

---

## Tabla de contenidos

1. [¿Qué es este proyecto?](#1-qué-es-este-proyecto)
2. [Estructura de carpetas](#2-estructura-de-carpetas)
3. [Arquitectura Hexagonal — la idea central](#3-arquitectura-hexagonal--la-idea-central)
4. [Las capas y sus responsabilidades](#4-las-capas-y-sus-responsabilidades)
5. [Puertos de entrada y salida](#5-puertos-de-entrada-y-salida)
6. [Interfaces en Java vs TypeScript](#6-interfaces-en-java-vs-typescript)
7. [Dependency Injection manual](#7-dependency-injection-manual)
8. [El Composition Root](#8-el-composition-root)
9. [Archivo por archivo](#9-archivo-por-archivo)
10. [Flujo completo de una request](#10-flujo-completo-de-una-request)
11. [Qué capas conocen a cuáles](#11-qué-capas-conocen-a-cuáles)
12. [Maven — qué hace en este proyecto](#12-maven--qué-hace-en-este-proyecto)
13. [Cómo compilar, correr y probar](#13-cómo-compilar-correr-y-probar)

---

## 1. ¿Qué es este proyecto?

Una API REST mínima con dos recursos: **usuarios** y **tareas**. Se pueden crear, listar, y asignar tareas a usuarios.

Lo interesante no es lo que hace, sino **cómo está organizado**: sigue Arquitectura Hexagonal (también llamada Ports & Adapters). Es un proyecto de referencia/enseñanza, portado desde una versión TypeScript.

**Stack:**
- Java 21
- Maven (build tool, equivalente a npm/yarn + scripts)
- HTTP server del propio JDK (`com.sun.net.httpserver`) — sin Express, sin Spring
- Sin dependencias externas. Zero. Nada en `node_modules`.

---

## 2. Estructura de carpetas

```
src/main/java/com/hexatest/
│
├── main/
│   └── Main.java                         ← punto de entrada (como index.ts)
│
├── core/                                 ← el corazón de la app, sin frameworks
│   ├── domain/
│   │   ├── users/User.java               ← entidad Usuario
│   │   └── tasks/Task.java               ← entidad Tarea
│   └── application/
│       ├── ports/
│       │   ├── input/                    ← contratos de lo que se puede pedir
│       │   │   ├── ICreateUserUseCase.java
│       │   │   ├── IGetUsersUseCase.java
│       │   │   ├── ICreateTaskUseCase.java
│       │   │   ├── IGetTasksUseCase.java
│       │   │   └── IAssignTaskToUserUseCase.java
│       │   └── output/                   ← contratos de lo que se necesita de infra
│       │       ├── UserRepository.java
│       │       └── TaskRepository.java
│       └── usecases/
│           ├── users/
│           │   ├── CreateUserUseCase.java
│           │   └── GetUsersUseCase.java
│           └── tasks/
│               ├── CreateTaskUseCase.java
│               ├── GetTasksUseCase.java
│               └── AssignTaskToUserUseCase.java
│
└── adapters/                             ← todo lo que conecta con el mundo externo
    ├── input/http/
    │   ├── HttpApp.java                  ← servidor + router (como app.ts + routes/)
    │   ├── JsonSerializer.java           ← JSON manual (como res.json() de Express)
    │   └── controllers/
    │       ├── users/
    │       │   ├── GetUsersController.java
    │       │   └── CreateUserController.java
    │       └── tasks/
    │           ├── GetTasksController.java
    │           ├── CreateTaskController.java
    │           └── AssignTaskToUserController.java
    └── output/repositories/
        ├── InMemoryUserRepository.java
        └── InMemoryTaskRepository.java
```

**Comparación con TypeScript:**

```
TS:   src/routes/users.routes.ts     →  Java: adapters/input/http/controllers/users/
TS:   src/usecases/createUser.ts     →  Java: core/application/usecases/users/CreateUserUseCase.java
TS:   src/repositories/userRepo.ts   →  Java: adapters/output/repositories/InMemoryUserRepository.java
TS:   src/main/http.ts               →  Java: main/Main.java  (composition root)
```

---

## 3. Arquitectura Hexagonal — la idea central

Imagina la app como un hexágono:

```
                    ┌─────────────────────────────┐
  HTTP request ───► │        ADAPTERS              │
                    │   (controllers, repos)        │
                    │                               │
                    │  ┌─────────────────────────┐  │
                    │  │        CORE              │  │
                    │  │                          │  │
                    │  │  ┌──────────────────┐   │  │
                    │  │  │     DOMAIN        │   │  │
                    │  │  │  (User, Task)     │   │  │
                    │  │  └──────────────────┘   │  │
                    │  │                          │  │
                    │  │  Use Cases + Ports        │  │
                    │  └─────────────────────────┘  │
                    │                               │
                    └─────────────────────────────┘
```

**La regla de oro:** Las dependencias siempre apuntan hacia adentro.

- Los adapters (HTTP, base de datos) dependen del core.
- El core **nunca** sabe que existe HTTP, ni que existe una base de datos.
- El core solo habla con interfaces (ports).

Esto significa: si mañana cambias Express por Fastify, o MongoDB por PostgreSQL, el core no cambia ni una línea.

**En TypeScript también puedes hacer esto**, pero Java lo hace más explícito con `interface` e `implements` obligatorios.

---

## 4. Las capas y sus responsabilidades

### Capa Domain (`core/domain/`)

Las entidades del negocio. Son clases simples con datos. No saben nada de HTTP, ni de bases de datos.

**TypeScript equivalente:**
```typescript
// TS
export class User {
  constructor(public id: string, public name: string) {}
}
```

```java
// Java
public class User {
    private final String id;
    private final String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId()   { return id; }
    public String getName() { return name; }
}
```

Diferencias clave:
- Java no tiene `public` en los parámetros del constructor. Tienes que declarar los campos arriba y asignarlos con `this.id = id`.
- `final` = inmutable (como `readonly` en TypeScript o `const` en objetos).
- Los getters (`getId()`, `getName()`) son el equivalente de acceder a `user.id` en TS. En Java, los campos son privados por convención.

### Capa Application (`core/application/`)

Aquí vive la lógica de negocio. Los use cases orquestan: reciben datos, llaman al repositorio, retornan resultados. No saben de HTTP. No saben de bases de datos. Solo hablan con interfaces.

### Capa Adapters (`adapters/`)

Conecta el mundo externo con el core:
- **Input adapters** (controllers): reciben HTTP requests, las traducen a llamadas de use cases.
- **Output adapters** (repositories): implementan las interfaces de almacenamiento que el core necesita.

---

## 5. Puertos de entrada y salida

Un **puerto** es simplemente una interfaz. Define un contrato.

### Puerto de entrada (Input Port)

Define **qué puede pedirle el mundo exterior al core**.

```java
// core/application/ports/input/ICreateUserUseCase.java
public interface ICreateUserUseCase {
    User execute(String name);
}
```

En TypeScript sería:
```typescript
interface ICreateUserUseCase {
  execute(name: string): User;
}
```

Los controllers no llaman directamente a `CreateUserUseCase`. Llaman a `ICreateUserUseCase`. Esto es importante: el controller depende de la abstracción, no de la implementación.

### Puerto de salida (Output Port)

Define **qué necesita el core de la infraestructura**.

```java
// core/application/ports/output/UserRepository.java
public interface UserRepository {
    List<User> findAll();
    void create(User user);
}
```

`CreateUserUseCase` no sabe si los datos van a un ArrayList, a MySQL, o a MongoDB. Solo sabe que puede llamar `userRepository.create(user)`. Quién lo implementa lo decide el mundo exterior.

**Visualización:**

```
MUNDO EXTERIOR          PUERTO            CORE
─────────────          ────────          ─────────────────────
CreateUserController ──► ICreateUserUseCase ──► CreateUserUseCase
                                                      │
                                                      ▼
                                              UserRepository (interfaz)
                                                      │
InMemoryUserRepository ◄─────────────────────────────┘
(implementa la interfaz)
```

El core define qué necesita (output port = `UserRepository`). El adapter de salida lo implementa. Las flechas del adapter apuntan hacia el core, no al revés.

---

## 6. Interfaces en Java vs TypeScript

En TypeScript, las interfaces son opcionales y estructurales (duck typing):

```typescript
// TS — si el objeto tiene execute(), funciona
interface ICreateUserUseCase {
  execute(name: string): User;
}

// Funciona aunque no digas explícitamente que implementas la interfaz
const useCase = { execute: (name: string) => new User('1', name) };
```

En Java, las interfaces son **nominales** y **obligatorias**. La clase tiene que declarar explícitamente que implementa la interfaz:

```java
// Java — tiene que decir "implements"
public class CreateUserUseCase implements ICreateUserUseCase {

    @Override                         // ← anotación que dice "este método viene de la interfaz"
    public User execute(String name) {
        // ...
    }
}
```

Si declaras `implements ICreateUserUseCase` pero no implementas el método `execute`, el compilador falla. Es un contrato verificado en tiempo de compilación.

`@Override` es opcional pero recomendado: hace que el compilador confirme que el método realmente existe en la interfaz.

---

## 7. Dependency Injection manual

Dependency Injection (DI) es simplemente: **pasar las dependencias por el constructor**, en lugar de crearlas internamente.

**Sin DI (mal):**
```java
public class CreateUserUseCase {
    private final UserRepository userRepository = new InMemoryUserRepository(); // ← hardcodeado

    public User execute(String name) { ... }
}
```

El use case crea su propio repositorio. Esto acopla el core a la implementación concreta.

**Con DI (bien):**
```java
public class CreateUserUseCase implements ICreateUserUseCase {

    private final UserRepository userRepository; // ← depende de la INTERFAZ

    public CreateUserUseCase(UserRepository userRepository) { // ← recibe lo que necesita
        this.userRepository = userRepository;
    }

    @Override
    public User execute(String name) {
        User user = new User(UUID.randomUUID().toString(), name);
        userRepository.create(user); // ← no sabe si es InMemory, MySQL, etc.
        return user;
    }
}
```

Ahora `CreateUserUseCase` no sabe qué implementación usa. Quien lo instancia decide eso. Eso es el Composition Root.

En TypeScript hacías lo mismo:
```typescript
class CreateUserUseCase {
  constructor(private userRepository: UserRepository) {}

  execute(name: string): User {
    const user = new User(crypto.randomUUID(), name);
    this.userRepository.create(user);
    return user;
  }
}
```

Idéntico concepto, sintaxis diferente.

**Frameworks de DI en Java** (como Spring) hacen esto automáticamente con anotaciones (`@Autowired`, `@Injectable`). Aquí lo hacemos a mano para que se entienda qué pasa por debajo.

---

## 8. El Composition Root

Es **el único lugar** donde se instancian clases concretas. En este proyecto es `Main.java`. Equivale a `src/main/http.ts` en el proyecto TypeScript.

```java
// Main.java — archivo completo
public class Main {
    public static void main(String[] args) throws Exception {

        // 1. Output adapters — infraestructura concreta
        var userRepository = new InMemoryUserRepository();
        var taskRepository = new InMemoryTaskRepository();

        // 2. Use cases — reciben interfaces, no implementaciones
        var createUserUseCase = new CreateUserUseCase(userRepository);
        var getUsersUseCase   = new GetUsersUseCase(userRepository);
        // ...

        // 3. Input adapters — reciben interfaces de use cases
        var createUserController = new CreateUserController(createUserUseCase);
        var getUsersController   = new GetUsersController(getUsersUseCase);
        // ...

        // 4. Servidor HTTP
        var app = new HttpApp(getTasksController, createTaskController, ...);
        app.start(3000);
    }
}
```

**¿Por qué importa el orden?**

```
InMemoryUserRepository    ← no depende de nadie
        ↓
  CreateUserUseCase       ← depende de UserRepository (interfaz)
        ↓
CreateUserController      ← depende de ICreateUserUseCase (interfaz)
        ↓
      HttpApp             ← depende de los controllers
```

Solo puedes crear una clase cuando ya tienes todo lo que necesita su constructor.

**`var` en Java 21:**

```java
var userRepository = new InMemoryUserRepository();
// equivale a:
InMemoryUserRepository userRepository = new InMemoryUserRepository();
```

`var` es inferencia de tipos, como en TypeScript. El compilador sabe el tipo. Disponible desde Java 10.

**`public static void main(String[] args)`:**

En TypeScript, el punto de entrada es simplemente el archivo que ejecutas:
```typescript
// http.ts — se ejecuta directamente
const app = buildApp();
app.listen(3000);
```

En Java, el punto de entrada es siempre un método `main` con esa firma exacta. La JVM busca ese método cuando arranca.

---

## 9. Archivo por archivo

### `core/domain/users/User.java`

```java
public class User {
    private final String id;    // final = readonly en TS
    private final String name;

    public User(String id, String name) {  // constructor explícito
        this.id = id;
        this.name = name;
    }

    public String getId()   { return id; }    // getter — equivale a user.id en TS
    public String getName() { return name; }  // getter — equivale a user.name en TS
}
```

`private final`: el campo no es visible desde fuera y no puede cambiar después de asignarse en el constructor.

### `core/domain/tasks/Task.java`

Similar a `User`, pero `userId` es mutable (sin `final`) porque se asigna después cuando se hace assign:

```java
private String userId;  // nullable — null cuando la tarea no tiene usuario asignado

public void setUserId(String userId) { this.userId = userId; }
```

Equivale a `userId?: string` en TypeScript — campo opcional que empieza como undefined/null.

### `core/application/ports/input/ICreateUserUseCase.java`

```java
public interface ICreateUserUseCase {
    User execute(String name);
}
```

Solo define el contrato. Sin implementación. Los controllers dependen de esto.

### `core/application/ports/output/UserRepository.java`

```java
public interface UserRepository {
    List<User> findAll();
    void create(User user);
}
```

`List<User>` = array tipado. `<User>` es el generic, equivale a `User[]` en TypeScript.
`void` = la función no retorna nada (como `: void` en TS).

### `core/application/usecases/users/CreateUserUseCase.java`

```java
public class CreateUserUseCase implements ICreateUserUseCase {

    private final UserRepository userRepository;

    public CreateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User execute(String name) {
        User user = new User(UUID.randomUUID().toString(), name);
        userRepository.create(user);
        return user;
    }
}
```

`UUID.randomUUID().toString()` = `crypto.randomUUID()` en Node.js/TS.

### `adapters/output/repositories/InMemoryUserRepository.java`

```java
public class InMemoryUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>(List.of(
        new User("1", "Hans"),
        new User("2", "Juan")
    ));

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);  // retorna copia, no referencia directa
    }

    @Override
    public void create(User user) {
        users.add(user);
    }
}
```

`ArrayList` = Array mutable en Java. `List.of(...)` = array literal inmutable, se usa para inicializar.
`new ArrayList<>(List.of(...))` = copiar el array literal a uno mutable.

Equivalente TypeScript:
```typescript
class InMemoryUserRepository implements UserRepository {
  private users: User[] = [new User('1', 'Hans'), new User('2', 'Juan')];

  findAll(): User[] { return [...this.users]; }
  create(user: User): void { this.users.push(user); }
}
```

### `adapters/output/repositories/InMemoryTaskRepository.java`

El método `assign` usa Java Streams — equivalente a `.find()` + `.filter()` de arrays en JS:

```java
public void assign(String taskId, String userId) {
    Task task = tasks.stream()              // convierte List a Stream (como .values() en TS)
        .filter(t -> t.getId().equals(taskId))  // como .filter(t => t.id === taskId)
        .findFirst()                        // como .find() — retorna Optional
        .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
                                            // si no encuentra, lanza excepción

    task.setUserId(userId);
}
```

`t -> t.getId().equals(taskId)` es una lambda (función anónima). En TypeScript: `t => t.id === taskId`.

`.equals()` en Java es el equivalente de `===` para objetos. Para primitivos, se usa `==`, pero para Strings y objetos siempre usa `.equals()`.

### `adapters/input/http/HttpApp.java`

```java
HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
server.createContext("/tasks", this::handleTasks);
server.createContext("/users", this::handleUsers);
server.start();
```

`this::handleTasks` es una **method reference** — equivale a `(exchange) => this.handleTasks(exchange)` en TS. Le pasa el método como callback.

`HttpServer.createContext` es el equivalente de `app.use('/tasks', router)` de Express, pero sin framework.

El dispatch de rutas es manual:
```java
private void handleTasks(HttpExchange exchange) throws IOException {
    String method = exchange.getRequestMethod();  // como req.method en Express
    String path   = exchange.getRequestURI().getPath();  // como req.path

    if ("GET".equals(method) && "/tasks".equals(path)) {
        getTasksController.handle(exchange);
        return;
    }
    // ...
}
```

`"GET".equals(method)` — en Java, para comparar Strings usa `.equals()`, nunca `==`. El `"GET"` va primero para evitar NullPointerException si `method` fuera null.

Para rutas con parámetros (`/tasks/{id}/assign`), usa regex porque no hay router:
```java
Pattern assignPattern = Pattern.compile("^/tasks/([^/]+)/assign$");
Matcher m = assignPattern.matcher(path);
if ("PATCH".equals(method) && m.matches()) {
    String taskId = m.group(1);  // como req.params.id en Express
    assignTaskToUserController.handle(exchange, taskId);
}
```

### `adapters/input/http/JsonSerializer.java`

Sin Jackson ni JSON.parse(). Serialización manual con strings:

```java
public static String toJson(User user) {
    return "{\"id\":\"" + user.getId() + "\",\"name\":\"" + user.getName() + "\"}";
}
```

`static` = no necesitas instanciar la clase para llamar al método. Como una función libre en TS: `JsonSerializer.toJson(user)`.

Para deserializar (leer el body), usa regex:
```java
public static String extractString(String json, String key) {
    Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
    Matcher m = p.matcher(json);
    return m.find() ? m.group(1) : null;
}
```

Equivale a `JSON.parse(body)[key]` en TS/Node.js.

### `adapters/input/http/controllers/users/CreateUserController.java`

```java
public class CreateUserController {

    private final ICreateUserUseCase createUserUseCase;  // depende de la INTERFAZ

    public CreateUserController(ICreateUserUseCase createUserUseCase) {
        this.createUserUseCase = createUserUseCase;
    }

    public void handle(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);
        String name = JsonSerializer.extractString(body, "name");

        if (name == null) {
            sendJson(exchange, 400, "{\"error\":\"name is required\"}");
            return;
        }

        User user = createUserUseCase.execute(name);
        sendJson(exchange, 201, JsonSerializer.toJson(user));
    }
}
```

Equivalente Express en TS:
```typescript
router.post('/users', (req, res) => {
  const { name } = req.body;
  if (!name) return res.status(400).json({ error: 'name is required' });
  const user = createUserUseCase.execute(name);
  res.status(201).json(user);
});
```

`throws IOException` — en Java hay excepciones **checked** (obligatorio declarar o capturar) y **unchecked** (RuntimeException, opcionales). `IOException` es checked porque el I/O puede fallar. Lo declaras con `throws` para decir "este método puede lanzar esta excepción, el que me llame que la maneje".

---

## 10. Flujo completo de una request

Ejemplo: `POST /users` con body `{"name": "Carlos"}`

### Paso 1 — La JVM arranca `Main.java`

La JVM busca el método `public static void main(String[] args)` y lo ejecuta. Esto es lo que ocurre cuando haces `java -jar hexa-test-java-1.0.0.jar`.

### Paso 2 — `Main.java` construye todo el grafo de dependencias

```
new InMemoryUserRepository()
        ↓ (pasado como UserRepository)
new CreateUserUseCase(userRepository)
        ↓ (pasado como ICreateUserUseCase)
new CreateUserController(createUserUseCase)
        ↓ (pasado a HttpApp)
new HttpApp(..., createUserController, ...)
        ↓
app.start(3000)  ←  el servidor HTTP queda escuchando
```

### Paso 3 — Llega la request HTTP

El JDK recibe `POST /users` y llama al handler registrado para `/users`:

```java
server.createContext("/users", this::handleUsers);
//                              ↑
//                  handleUsers(HttpExchange exchange) se ejecuta
```

### Paso 4 — `HttpApp.handleUsers()` hace el dispatch

```java
private void handleUsers(HttpExchange exchange) {
    String method = exchange.getRequestMethod();  // "POST"
    String path   = exchange.getRequestURI().getPath();  // "/users"

    if ("POST".equals(method) && "/users".equals(path)) {
        createUserController.handle(exchange);  // ← delega al controller
        return;
    }
}
```

### Paso 5 — `CreateUserController.handle()` procesa la request

```java
String body = readBody(exchange);           // lee '{"name":"Carlos"}'
String name = JsonSerializer.extractString(body, "name");  // extrae "Carlos"

User user = createUserUseCase.execute(name);  // llama al use case con "Carlos"
```

El controller no sabe qué use case concreto es. Solo sabe que tiene un `ICreateUserUseCase`.

### Paso 6 — `CreateUserUseCase.execute()` aplica la lógica de negocio

```java
public User execute(String name) {
    User user = new User(UUID.randomUUID().toString(), name);  // new User("uuid-generado", "Carlos")
    userRepository.create(user);  // delega al repositorio (también una interfaz)
    return user;
}
```

El use case no sabe si el repositorio es InMemory, PostgreSQL, o DynamoDB.

### Paso 7 — `InMemoryUserRepository.create()` guarda el usuario

```java
public void create(User user) {
    users.add(user);  // lo agrega al ArrayList en memoria
}
```

### Paso 8 — La respuesta vuelve hacia arriba

```
InMemoryUserRepository  →  retorna void (nada)
CreateUserUseCase       →  retorna User{ id: "uuid", name: "Carlos" }
CreateUserController    →  serializa a JSON y envía la respuesta HTTP
```

```java
sendJson(exchange, 201, JsonSerializer.toJson(user));
// envía: HTTP 201 {"id":"uuid-generado","name":"Carlos"}
```

### Diagrama del flujo completo

```
HTTP Request: POST /users {"name":"Carlos"}
        │
        ▼
   HttpServer (JDK)
        │
        ▼
   HttpApp.handleUsers()          ← adapter de entrada (routing)
        │
        ▼
   CreateUserController.handle()  ← adapter de entrada (controller)
        │  extrae "Carlos" del body
        ▼
   ICreateUserUseCase.execute()   ← PUERTO DE ENTRADA (interfaz)
        │
        ▼
   CreateUserUseCase.execute()    ← use case (lógica de negocio)
        │  crea User con UUID
        ▼
   UserRepository.create()        ← PUERTO DE SALIDA (interfaz)
        │
        ▼
   InMemoryUserRepository.create() ← adapter de salida
        │  guarda en ArrayList
        ▼
   (retorna void)
        │
        ▼
   CreateUserUseCase              ← retorna User
        │
        ▼
   CreateUserController           ← serializa User a JSON
        │
        ▼
HTTP Response: 201 {"id":"...","name":"Carlos"}
```

---

## 11. Qué capas conocen a cuáles

Esta es la regla más importante de la arquitectura:

```
┌────────────────────────────────────────────────────────────────┐
│                                                                │
│   adapters/input   →  core/application/ports/input  (interfaz)│
│   adapters/output  →  core/application/ports/output (interfaz)│
│   core/usecases    →  core/domain                             │
│   core/usecases    →  core/application/ports/output (interfaz)│
│                                                                │
│   core/domain      →  NADIE                                   │
│   core/usecases    →  NADIE fuera del core                    │
│   core/ports       →  NADIE fuera del core                    │
│                                                                │
└────────────────────────────────────────────────────────────────┘
```

**Lo que NUNCA debe ocurrir:**
- `core/` importa algo de `adapters/` — prohibido
- `core/domain/` importa algo de `core/application/` — prohibido
- Un use case importa un controller — prohibido

**Lo que SÍ está permitido:**
- Un controller importa la interfaz `ICreateUserUseCase` — ok (depende del puerto, no de la implementación)
- Un use case importa `UserRepository` (interfaz del output port) — ok
- `InMemoryUserRepository` importa `UserRepository` para implementarla — ok (el adapter implementa el puerto)

**¿Por qué apuntar hacia adentro?**

Si el core dependiera de adapters, cambiar la base de datos o el framework HTTP obligaría a modificar el core. Con las dependencias apuntando hacia adentro, puedes reemplazar cualquier adapter sin tocar la lógica de negocio.

---

## 12. Maven — qué hace en este proyecto

Maven es el equivalente de npm/yarn en el ecosistema Java. Lee `pom.xml` (como `package.json`).

```xml
<groupId>com.hexatest</groupId>        <!-- como el "name" en package.json (org/scope) -->
<artifactId>hexa-test-java</artifactId> <!-- nombre del proyecto -->
<version>1.0.0</version>               <!-- versión -->

<properties>
  <maven.compiler.source>21</maven.compiler.source>  <!-- Java 21 -->
  <exec.mainClass>com.hexatest.main.Main</exec.mainClass>  <!-- clase con main() -->
</properties>
```

**Sin dependencias externas:**

El bloque `<dependencies>` está vacío. Todo viene del JDK (la plataforma de Java). En Node.js sería como un proyecto sin nada en `node_modules`.

**Los plugins de Maven** son como scripts en `package.json`:

| Maven | npm equivalente |
|---|---|
| `mvn clean compile` | `npm run build` |
| `mvn package` | `npm run build` → genera el `.jar` |
| `mvn exec:java` | `node dist/main.js` o `npm start` |
| `mvn test` | `npm test` |

**¿Qué genera Maven?**

```
target/
├── hexa-test-java-1.0.0.jar   ← el ejecutable (como dist/ en TS)
└── classes/                   ← los .class compilados (como dist/*.js)
```

El `.jar` (Java ARchive) es un zip con todos los `.class`. Se ejecuta con `java -jar`.

---

## 13. Cómo compilar, correr y probar

### Compilar

```bash
mvn clean compile
```

`clean` elimina el directorio `target/` (archivos anteriores).
`compile` compila todos los `.java` a `.class` en `target/classes/`.

### Empaquetar (generar el JAR)

```bash
mvn package
```

Genera `target/hexa-test-java-1.0.0.jar`.

### Correr la aplicación

**Opción 1 — con Maven (más rápido en desarrollo):**
```bash
mvn exec:java
```

**Opción 2 — ejecutando el JAR directamente:**
```bash
java -jar target/hexa-test-java-1.0.0.jar
```

La app arranca en `http://localhost:3000`.

### Probar los endpoints

**Listar usuarios:**
```bash
curl http://localhost:3000/users
# [{"id":"1","name":"Hans"},{"id":"2","name":"Juan"}]
```

**Crear usuario:**
```bash
curl -X POST http://localhost:3000/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Carlos"}'
# {"id":"uuid-generado","name":"Carlos"}
```

**Listar tareas:**
```bash
curl http://localhost:3000/tasks
# [{"id":"1","title":"Learn Hexagonal","userId":null}]
```

**Crear tarea:**
```bash
curl -X POST http://localhost:3000/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Implement Ports"}'
# {"id":"uuid-generado","title":"Implement Ports","userId":null}
```

**Asignar tarea a usuario:**
```bash
curl -X PATCH http://localhost:3000/tasks/1/assign \
  -H "Content-Type: application/json" \
  -d '{"userId":"1"}'
# {"ok":true}
```

**Nota:** Los datos son in-memory, se pierden cuando reinicias la app.

---

## Resumen de diferencias Java vs TypeScript

| Concepto | TypeScript | Java |
|---|---|---|
| Punto de entrada | archivo ejecutado directamente | `public static void main(String[] args)` |
| Interfaces | estructurales (duck typing) | nominales (`implements` obligatorio) |
| Campos del constructor | `constructor(public id: string)` | declarar campos + asignar en constructor |
| Inmutabilidad | `readonly` | `final` |
| Tipos genéricos | `User[]` o `Array<User>` | `List<User>` |
| Array mutable | `User[]` | `ArrayList<User>` |
| Comparar strings | `===` | `.equals()` |
| null check | `!value` o `value === null` | `value == null` |
| Funciones anónimas | `x => x + 1` | `x -> x + 1` |
| Método referenciado | `obj.method.bind(obj)` | `obj::method` |
| UUID | `crypto.randomUUID()` | `UUID.randomUUID().toString()` |
| `console.log` | `console.log(...)` | `System.out.println(...)` |
| `package.json` | `package.json` | `pom.xml` |
| Build tool | npm/yarn | Maven/Gradle |
| Dependencias | `node_modules/` | `~/.m2/repository/` |
| Ejecutable final | `dist/index.js` | `target/app.jar` |
