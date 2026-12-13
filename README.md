# Control de Stock

Aplicación web para controlar el stock de un comercio con varios depósitos: registra ingresos, egresos y transferencias, impide sacar más de lo que hay, genera alertas automáticas cuando un producto queda en su stock mínimo y guarda el historial de todos los movimientos.

Examen final de **Programación Avanzada** · 2.º cuatrimestre 2026 · Docente: Lautaro Chiappero
**Autor:** Damian Mayer

## Problema

Un comercio controla su stock a mano. Se vende más de lo que hay, no se sabe cuánto hay en cada depósito, nadie se entera a tiempo de un faltante y no queda historial de lo que entra y sale.

## Funcionalidades

| Caso de uso | Descripción | Rol |
|---|---|---|
| CU3 | Iniciar y cerrar sesión | Todos |
| CU9 | Consultar el stock por depósito, con filtros (depósito, producto, solo stock bajo) y paginación | Todos |
| CU1 | Registrar un egreso de stock | Todos |
| CU6 | Registrar un ingreso de stock | Todos |
| CU11 | Transferir stock entre depósitos | Todos |
| CU2 | Consultar un movimiento registrado y su alerta | Todos |
| CU7 | Ver las alertas de stock bajo pendientes y marcarlas como atendidas | Todos |
| CU8 | Historial de movimientos con filtros (depósito, tipo, producto, fechas) y paginación | Todos |
| CU5 | Gestionar productos (alta, edición, baja lógica) y asignarlos a depósitos con su stock mínimo | Administrador |
| CU4 | Gestionar categorías (alta, edición, baja) | Administrador |
| CU10 | Gestionar depósitos (alta, edición, baja lógica) | Administrador |
| CU12 | Administrar usuarios (alta, activar y desactivar) | Administrador |

### Reglas de negocio

| Regla | Descripción |
|---|---|
| **RN1** | Un egreso o una transferencia no puede sacar más de lo que hay en ese depósito |
| **RN2** | Si un egreso deja la cantidad en el stock mínimo o por debajo, se genera una alerta automática (patrón Observer). Los ingresos no generan alertas |
| **RN3** | La cantidad de todo movimiento debe ser mayor a 0 |
| **RN4** | No se opera con productos dados de baja: un producto solo se puede dar de baja si no tiene stock en ningún depósito, y una vez dado de baja no recibe ingresos ni aparece en el stock. Lo mismo vale para los depósitos |
| **RN5** | Un producto tiene como máximo una existencia por depósito |
| **RN6** | El stock solo cambia a través de movimientos, para que quede en el historial. Al asignar un producto a un depósito empieza en 0 |

Una **transferencia** se registra como dos movimientos en una sola transacción: un egreso en el depósito de origen y un ingreso en el de destino. Si algo falla, no se aplica ninguno de los dos.

## Usuarios de demostración

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Todo |
| `operador` | `operador123` | Operador | Stock, movimientos, alertas e historial |

Las contraseñas se guardan cifradas con BCrypt. Son datos ficticios, solo para la demostración.

---

## Ejecutar el paquete para Windows (sin instalar nada)

El paquete incluye su propio Java, así que **no hace falta tener Java instalado**.

1. Descomprimir `ControlStock.zip` en cualquier carpeta (por ejemplo, el Escritorio). Las carpetas `app` y `runtime` tienen que quedar junto a `ControlStock.exe`.
2. Hacer doble clic en **`ControlStock.exe`**. Se abre una ventana de consola con el registro de la aplicación.
3. Esperar a que aparezca la línea **`Started ControlStockApplication`** (unos segundos).
4. Abrir en el navegador: **http://localhost:8080** e ingresar con uno de los usuarios de demostración.

**Para detener la aplicación:** cerrar la ventana de consola.

**Dónde quedan los datos:** en `C:\Users\<usuario>\ControlStock\`. La primera vez se cargan los datos de demostración, y lo que se registre después se conserva al cerrar y volver a abrir. **Para volver a los datos iniciales**, cerrar la aplicación y borrar esa carpeta.

### Avisos de Windows

El ejecutable no tiene firma digital, así que Windows puede mostrar alguno de estos avisos:

| Aviso | Qué hacer |
|---|---|
| **"Windows protegió su PC"** (SmartScreen, recuadro azul) | Hacer clic en **Más información** → **Ejecutar de todas formas** |
| **Firewall de Windows** pide permiso para Java | Se puede **Permitir** o **Cancelar**: la aplicación funciona igual en `localhost` |
| **"El Control inteligente de aplicaciones bloqueó..."** (Windows 11) | Bloquea los programas sin firma. Arrancar la aplicación con el Java incluido en el paquete, como se explica abajo |

**Forma alternativa de arrancar** (si Windows bloquea el `.exe`): abrir PowerShell dentro de la carpeta `ControlStock` y ejecutar:

```powershell
& ".\runtime\bin\java.exe" "-Dspring.profiles.active=demo" -jar ".\app\control-stock-0.0.1-SNAPSHOT.jar"
```

Hace lo mismo que el `.exe`: usa el Java del paquete, el perfil de demostración y los mismos datos. Se detiene con `Ctrl + C`.

### Problemas habituales

| Problema | Solución |
|---|---|
| La consola se cierra enseguida o muestra *"Port 8080 was already in use"* | Otro programa usa el puerto 8080 (por ejemplo, otra instancia de la aplicación o Tomcat de XAMPP). Cerrarlo y volver a abrir |
| El navegador dice que no puede conectarse | Esperar a ver `Started ControlStockApplication` en la consola antes de abrir la página |
| Un cambio de estilo no se ve | Recargar sin caché con `Ctrl + F5` |

---

## Ejecutar desde el código fuente

### Requisitos

- **JDK 17 o superior** (probado con JDK 25.0.2).
- **No hace falta instalar Maven:** el proyecto incluye el Maven Wrapper (`mvnw` / `mvnw.cmd`), que lo descarga la primera vez.

### Ejecutar

```bash
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Cuando aparece `Started ControlStockApplication`, la aplicación está en **http://localhost:8080**. Se detiene con `Ctrl + C`.

### Base de datos

Se usa **H2 en archivo**: los datos se guardan en la carpeta `data/` del proyecto y se conservan al reiniciar. La carpeta está excluida de Git.

- Hibernate crea las tablas que falten a partir de las entidades (`ddl-auto=update`), sin borrar datos.
- **Para volver a los datos iniciales**, detener la aplicación y borrar la carpeta `data/`.

**Consola web de H2** (solo administrador): http://localhost:8080/h2-console

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/stockdb` (con el paquete: `jdbc:h2:file:~/ControlStock/stockdb`) |
| User Name | `sa` |
| Password | *(vacío)* |

### Perfiles de configuración

| Perfil | Archivo | Se usa para | Base de datos |
|---|---|---|---|
| *(por defecto)* | `application.properties` | Desarrollo con `mvnw spring-boot:run` | `./data/stockdb` |
| `demo` | `application-demo.properties` | El paquete para Windows | `~/ControlStock/stockdb`, sin mostrar el SQL en consola |
| `test` | `src/test/resources/application-test.properties` | Las pruebas automáticas | En memoria, se borra al terminar |

### Datos de demostración

`CargadorDatosDemo` carga `src/main/resources/datos-demo.sql` y crea los usuarios de demostración, **solo si la base está vacía** (la primera vez):

| Datos | Cantidad |
|---|---|
| Categorías | 4 (Almacén, Limpieza, Bebidas, Perfumería) |
| Depósitos | 3 (Central, Sucursal Norte, Sucursal Sur) |
| Productos | 10 |
| Existencias (stock de un producto en un depósito) | 22, de las cuales 4 están en el stock mínimo o por debajo |
| Usuarios | 2 (`admin` y `operador`) |

Todos los datos son ficticios.

### Generar el paquete para Windows

Desde la raíz del proyecto, con la aplicación detenida:

```powershell
Remove-Item -Recurse -Force dist
.\mvnw.cmd clean package
New-Item -ItemType Directory -Force target\paquete
Copy-Item target\control-stock-0.0.1-SNAPSHOT.jar target\paquete\
& "C:\Program Files\Java\jdk-25.0.2\bin\jpackage.exe" --type app-image --name ControlStock --input target\paquete --main-jar control-stock-0.0.1-SNAPSHOT.jar --dest dist --win-console --jlink-options "--strip-debug --no-man-pages --no-header-files" --java-options "-Dspring.profiles.active=demo"
```

El resultado queda en `dist\ControlStock\` (unos 200 MB, porque incluye Java). Para entregarlo, se comprime esa carpeta en un ZIP.

| Opción | Para qué |
|---|---|
| `--type app-image` | Una carpeta con el `.exe`, sin instalador |
| `--win-console` | Muestra la consola: se ve el registro y se detiene cerrándola |
| `--jlink-options` | Achica el Java incluido, pero conserva `java.exe` para la forma alternativa de arrancar |
| `--java-options` | Activa el perfil `demo` |

---

## Pruebas automatizadas

```bash
# Windows (PowerShell)
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

Resultado esperado: **52 tests, 0 fallas, `BUILD SUCCESS`**.

| Clase | Tests | Qué cubre |
|---|---|---|
| `InventarioServiceTest` | 19 | Egresos (RN1, RN2, RN3), ingresos, transferencias (el total no cambia, no queda a medias, alerta solo en el origen) e historial (filtros, orden, "hasta" incluye todo el día) |
| `ProductoServiceTest` | 8 | Código único y normalizado, edición sin cambiar el código, RN4, asignación a depósitos y que un producto dado de baja no aparezca en el stock |
| `CategoriaServiceTest` | 5 | Nombre único, edición, no se elimina una categoría con productos |
| `UsuarioServiceTest` | 4 | Contraseña guardada con BCrypt, nombre único, un administrador no se desactiva a sí mismo |
| `AlertaServiceTest` | 4 | Listado de pendientes, atender una alerta, no atenderla dos veces |
| `SeguridadTest` | 11 | Login correcto e incorrecto, usuario desactivado, permisos por rol (403) y protección CSRF, con MockMvc |
| `ControlStockApplicationTests` | 1 | La aplicación arranca |

Cada clase de servicio crea sus propios datos y deshace los cambios al terminar (`@Transactional`), así las pruebas no dependen entre sí ni de los datos de demostración. Hay casos válidos, inválidos y de límite.

## Seguridad

- **Login** con formulario propio y Spring Security; las contraseñas se guardan con **BCrypt**.
- **Permisos en el servidor:** las pantallas de administración (`/productos`, `/categorias`, `/depositos`, `/usuarios`, `/h2-console`) solo las abre un administrador. Ocultar los enlaces es solo comodidad; un operador que escriba la dirección recibe "No tenés permiso" (403).
- **CSRF:** todos los formularios que modifican datos llevan un código que Spring Security verifica.
- **Errores sin trazas:** páginas propias para 403, 4xx y 5xx, sin detalles técnicos.

## Arquitectura

**Capas:** Controller → Service → Repository → Entity. Las reglas de negocio están en los servicios, que usan `@Transactional`.

**Patrón Observer**, implementado en código propio: `InventarioService` (Subject) notifica cada movimiento a la interfaz `ObservadorStock` (Observer), y `AlertaStockBajoObserver` (ConcreteObserver) crea la alerta cuando un egreso deja el stock bajo. Para agregar otra reacción a los movimientos alcanza con otra clase que implemente `ObservadorStock`, sin modificar el servicio.

```
src/main/java/ar/edu/davinci/controlstock/
├── config/       Seguridad, carga de datos de demostración
├── controller/   Controllers web y manejo de errores
├── dto/          Formularios con sus validaciones
├── entity/       Entidades JPA y enums del dominio
├── repository/   Repositorios de Spring Data JPA
└── service/      Reglas de negocio, excepciones y patrón Observer
src/main/resources/
├── templates/    Vistas Thymeleaf y páginas de error
├── static/       CSS y JavaScript (filtros automáticos)
├── application.properties, application-demo.properties
├── datos-demo.sql
└── messages.properties
src/test/java/    Pruebas JUnit 5
docs/             Definición del proyecto y diagramas
```

## Versiones utilizadas

| Herramienta | Versión |
|---|---|
| Java | compilado para Java 17, probado y empaquetado con JDK 25.0.2 |
| Spring Boot | 4.0.9 (Spring Framework 7, Spring Security 7) |
| Hibernate ORM | 7.2.25 |
| Base de datos | H2 2.4.240 |
| Vistas | Thymeleaf 3.1, HTML, CSS y JavaScript |
| Pruebas | JUnit 5, Spring Security Test (MockMvc) |
| Construcción | Maven (mediante el Maven Wrapper) y jpackage |

## Licencias de terceros

La aplicación usa bibliotecas de código abierto, que se incluyen dentro del `.jar`:

| Componente | Licencia |
|---|---|
| Spring Boot, Spring Framework, Spring Security, Spring Data | Apache License 2.0 |
| Hibernate ORM | Apache License 2.0 |
| Thymeleaf y Thymeleaf Extras Spring Security | Apache License 2.0 |
| H2 Database | MPL 2.0 / EPL 1.0 |

El paquete para Windows incluye un entorno de ejecución de Java generado con `jlink` a partir del JDK de Oracle 25.0.2. Sus avisos y textos de licencia están en la carpeta `runtime\legal` del paquete.
