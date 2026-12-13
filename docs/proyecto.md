# Control de Stock: definición del proyecto

Examen final de **Programación Avanzada** · 2.º cuatrimestre 2026 · Docente: Lautaro Chiappero
**Autor:** Damian Mayer

## Problema

Un comercio con uno o más depósitos controla su stock a mano. Eso genera cuatro problemas:

- **Se vende más de lo que hay**, porque nadie verifica la cantidad disponible antes de registrar una salida.
- **No se sabe cuánto hay en cada depósito**: puede sobrar mercadería en uno y faltar en otro.
- **Nadie se entera a tiempo de un faltante**: cuando alguien se da cuenta, el producto ya se agotó.
- **No queda historial** de qué entró o salió, de qué depósito, cuándo ni por qué.

## Usuarios

| Rol | Qué hace |
|---|---|
| **Operador** | Consulta el stock; registra ingresos, egresos y transferencias; atiende las alertas y consulta el historial |
| **Administrador** | Todo lo del operador, y además gestiona productos, categorías, depósitos y usuarios |

![Diagrama de casos de uso](diagramas/casos-de-uso.png)

## Alcance

### Implementado

- Inicio de sesión con roles, contraseñas cifradas con BCrypt y protección CSRF.
- Consulta del stock de cada producto en cada depósito, con filtros automáticos y paginación.
- Registro de ingresos, egresos y transferencias entre depósitos, con validación en el servidor, reglas de negocio y transacciones.
- Alertas automáticas de stock bajo (patrón Observer), con una pantalla para verlas y marcarlas como atendidas.
- Historial de movimientos con filtros por depósito, tipo, producto y fechas.
- Gestión de productos (con baja lógica y asignación a depósitos), categorías, depósitos y usuarios.
- Datos persistentes en H2 en archivo, y datos de demostración ficticios.
- Páginas de error propias, sin detalles técnicos.
- Paquete ejecutable para Windows con Java incluido y perfil de demostración.
- 52 pruebas automáticas (JUnit 5 y MockMvc) y 45 pruebas manuales documentadas.

### Fuera de alcance

- Precios, facturación y cobros: el sistema controla cantidades, no dinero.
- Compras y proveedores.
- Varias empresas con datos separados.
- Lotes, vencimientos o seguimiento por unidad: los productos son intercambiables entre sí.

## Casos de uso

| CU | Nombre | Actor | Estado |
|---|---|---|---|
| CU1 | Registrar egreso de stock | Operador | ✅ |
| CU2 | Consultar movimiento registrado | Operador | ✅ |
| CU3 | Iniciar y cerrar sesión | Todos | ✅ |
| CU4 | Gestionar categorías | Administrador | ✅ |
| CU5 | Gestionar productos, con baja lógica y asignación a depósitos | Administrador | ✅ |
| CU6 | Registrar ingreso de stock | Operador | ✅ |
| CU7 | Ver y atender alertas | Operador | ✅ |
| CU8 | Historial de movimientos con filtros | Operador | ✅ |
| CU9 | Consultar stock por depósito | Operador | ✅ |
| CU10 | Gestionar depósitos, con baja lógica | Administrador | ✅ |
| CU11 | Transferir stock entre depósitos | Operador | ✅ |
| CU12 | Administrar usuarios | Administrador | ✅ |

El administrador puede hacer todo lo que hace el operador.

### CU1: Registrar egreso (flujo principal)

1. El operador abre el listado de stock (CU9) y elige una fila: un producto en un depósito.
2. Completa la cantidad y elige el motivo de una lista.
3. El sistema valida los datos (cantidad mayor a 0, motivo de la lista).
4. El sistema verifica que haya stock suficiente en ese depósito (RN1).
5. El sistema descuenta la cantidad, registra el movimiento y, si el stock quedó en el mínimo o por debajo, genera una alerta (RN2). Todo en una sola transacción.
6. El sistema muestra el movimiento registrado, con su alerta si la hubo (CU2).

**Flujos alternativos:**
- **3a.** Datos inválidos: se vuelve al formulario con un mensaje en cada campo.
- **4a.** Stock insuficiente: se vuelve al formulario con el mensaje *"Stock insuficiente en {depósito}: disponible {n}, solicitado {m}"*. No se guarda nada.

![Secuencia del egreso](diagramas/secuencia-egreso.png)

### CU11: Transferir stock entre depósitos (flujo principal)

1. El operador elige en el listado de stock un producto en un depósito de origen y toca *Transferir*.
2. Elige el depósito de destino (solo se ofrecen los otros depósitos activos donde el producto está asignado) y la cantidad.
3. El sistema valida los datos y verifica que haya stock suficiente en el origen (RN1).
4. En una sola transacción, resta la cantidad en el origen, la suma en el destino y registra dos movimientos: un egreso *"Transferencia a {destino}"* y un ingreso *"Transferencia desde {origen}"*.
5. Si el origen quedó en el mínimo o por debajo, se genera una alerta (RN2).
6. El sistema muestra el movimiento de salida.

**Flujos alternativos:**
- **2a.** El producto no está asignado a otro depósito: se avisa que un administrador tiene que asignarlo antes.
- **3a.** Stock insuficiente, destino igual al origen o destino no asignado: se vuelve al formulario con el mensaje. Ningún depósito cambia.

![Secuencia de la transferencia](diagramas/secuencia-transferencia.png)

## Reglas de negocio

| Regla | Descripción | Dónde se controla |
|---|---|---|
| **RN1** | Un egreso o una transferencia no puede sacar más de lo que hay **en ese depósito** | `InventarioService` |
| **RN2** | Si un egreso deja la cantidad en el stock mínimo o por debajo, se genera una alerta. El mínimo es un umbral de aviso: no bloquea operaciones. Los ingresos no generan alertas | `AlertaStockBajoObserver` |
| **RN3** | La cantidad de todo movimiento debe ser mayor a 0 | DTO (`@Min`) y `InventarioService` |
| **RN4** | No se opera con productos dados de baja: un producto solo se puede dar de baja si no tiene stock en ningún depósito, y una vez dado de baja no recibe ingresos ni aparece en el stock. Lo mismo vale para los depósitos | `ProductoService`, `DepositoService`, `InventarioService` |
| **RN5** | Un producto tiene como máximo una existencia por depósito | Restricción `unique` en la base y `ProductoService` |
| **RN6** | El stock solo cambia a través de movimientos, para que quede en el historial. Al asignar un producto a un depósito, empieza en 0 | `InventarioService`, `ProductoService` |

## Modelo de datos

![Diagrama de clases del dominio](diagramas/clases-dominio.png)

![Diagrama entidad-relación](diagramas/er.png)

## Arquitectura

Arquitectura en capas: **Controller → Service → Repository → Entity**, con Spring Security delante de los controllers.

![Arquitectura en capas](diagramas/capas.png)

### Patrón Observer

`InventarioService` (Subject) avisa cada movimiento registrado a la interfaz `ObservadorStock` (Observer). `AlertaStockBajoObserver` (ConcreteObserver) decide qué hacer: si es un egreso y el stock quedó bajo, guarda la alerta. Para agregar otra reacción a los movimientos alcanza con otra clase que implemente `ObservadorStock`, sin tocar el servicio.

![Patrón Observer](diagramas/patron.png)

## Decisiones de diseño

| Decisión | Por qué |
|---|---|
| `Existencia` como entidad intermedia | La relación entre Producto y Depósito tiene datos propios: la cantidad y el stock mínimo. Un mismo producto puede estar en varios depósitos |
| Sin precios | El sistema controla cantidades. Lo indicó el docente |
| Sin herencia por tipo de producto | La variedad se resuelve con Categoría: un rubro nuevo no requiere programar |
| Restricciones también en la base | `unique`, `not null` y `check` frenan datos inválidos aunque falle el código |
| Movimientos y alertas sin setters | Son registros históricos: no se modifican. Una alerta solo puede pasar a atendida (`marcarComoAtendida()`) |
| La alerta guarda el stock del momento | El stock actual cambia; la alerta conserva cuánto quedó cuando se generó, así se ve si ya se repuso |
| Una transferencia son dos movimientos | Cada movimiento pertenece a una existencia; así el historial de cada depósito queda completo y el Observer funciona sin cambios. `@Transactional` garantiza que se apliquen los dos o ninguno |
| El Observer solo reacciona a los egresos | Un ingreso aumenta el stock: generar una alerta mientras se repone no tiene sentido |
| Un DTO por formulario | Cada formulario recibe ids y valores de una lista, no entidades, y valida sin ensuciar el modelo. Los motivos de ingreso y de egreso son enums distintos |
| Baja lógica en productos, depósitos y usuarios | Los movimientos y el historial los referencian: no se pueden borrar. Se marcan inactivos y se pueden reactivar |
| Baja física en categorías | Nada histórico apunta a una categoría. Solo se borra si no tiene productos |
| El código de producto no se edita | Identifica al producto. El nombre y la categoría sí se pueden cambiar |
| Permisos controlados en el servidor | Ocultar un enlace es solo comodidad; Spring Security responde 403 aunque se escriba la dirección a mano |
| Spring Boot 4.0.9 | Spring Initializr ya no ofrece la línea 3.x. Cambio acordado con el docente |
| H2 en archivo y perfil `demo` | Los datos se conservan al reiniciar. El paquete guarda la base en la carpeta del usuario, donde siempre se puede escribir |

## Sugerencias del docente incorporadas

Después de la demostración del avance del segundo parcial:

1. **Stock bajo primero:** el listado ordena primero las existencias en el mínimo o por debajo.
2. **Filtros automáticos:** al cambiar un desplegable, una casilla o una fecha, la tabla se filtra sin tocar el botón (`static/js/filtros.js`, usado en Stock y en el Historial).
3. **Motivo de una lista:** los motivos de egreso e ingreso se eligen de un desplegable, validados en el servidor con los enums `MotivoEgreso` y `MotivoIngreso`.

## Registro de correcciones

| Entrega | Nota | Devolución | Cambios |
|---|---|---|---|
| Segundo parcial | 9 | Sin observaciones escritas | Se completó todo el alcance previsto para el final |

## Pruebas

- **52 pruebas automáticas** (JUnit 5): reglas de negocio de cada servicio, con casos válidos, inválidos y de límite, y permisos por rol con MockMvc. Detalle en el README.
- **45 pruebas manuales** documentadas en [pruebas-manuales.md](pruebas-manuales.md), todas con resultado correcto.
