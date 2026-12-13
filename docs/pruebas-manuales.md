# Pruebas manuales

Recorrido completo de la aplicación, hecho a mano en el navegador. Complementa las 52 pruebas automáticas: estas verifican lo que el usuario **ve** (pantallas, mensajes, permisos y el paquete para Windows).

## Cómo se ejecutaron

| Dato | Valor |
|---|---|
| Fecha | 13/12/2026 |
| Sistema | Windows 11 Pro |
| Navegador | Google Chrome |
| Versión probada | Paquete para Windows (`dist\ControlStock`), perfil `demo` |
| Datos iniciales | Base vacía: se borró `C:\Users\<usuario>\ControlStock` antes de empezar, así se cargan los datos de demostración |

**Los casos se ejecutan en orden**, porque cada uno parte de lo que dejó el anterior. Por ejemplo, el stock de la yerba en Sucursal Norte empieza en 6, queda en 3 después de P08 y en 13 después de P09.

Columna **Obtenido**: ✅ si el resultado coincidió con el esperado, ❌ si no (con una nota).

---

## 1. Inicio de sesión (CU3)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P01 | Contraseña incorrecta | Usuario `admin`, contraseña `xxx` → Ingresar | Vuelve al login con *"Usuario o contraseña incorrectos."* |✅|
| P02 | Ingreso correcto | Usuario `admin`, contraseña `admin123` → Ingresar | Entra a Stock. La barra dice *"Conectado como admin (administrador)"* |✅|

## 2. Consulta de stock (CU9)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P03 | Listado inicial | Abrir Stock | *22 resultados*, en 3 páginas. Las 4 filas de stock bajo (Azúcar Central, Lavandina Norte, Shampoo Norte, Jugo Sur) aparecen primero, resaltadas |✅|
| P04 | Filtro por depósito | Elegir *Sucursal Norte* en el desplegable | Se filtra solo, sin tocar el botón: *7 resultados* |✅|
| P05 | Filtro por producto | Limpiar → escribir `yerba` → Filtrar | *3 resultados*: Central (20), Sucursal Norte (6), Sucursal Sur (14) |✅|
| P06 | Solo stock bajo | Limpiar → marcar *Solo stock bajo* | Se filtra solo: *4 resultados* |✅|

## 3. Egresos (CU1) e ingresos (CU6)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P07 | Cantidad inválida | Yerba / Sucursal Norte → Registrar egreso. Cantidad vacía, después `abc`, después `0` | *"Ingresá la cantidad"*, *"Ingresá un número entero"* y *"La cantidad debe ser mayor a 0"*. No se guarda nada |✅|
| P08 | Más de lo que hay (RN1) | Mismo formulario: cantidad `7`, motivo *Venta* | *"Stock insuficiente en Sucursal Norte: disponible 6, solicitado 7"*. El formulario conserva lo escrito |✅|
| P09 | Egreso que deja el stock en el mínimo (RN2) | Cantidad `3`, motivo *Venta* | Pantalla *Movimiento registrado*: EGRESO de 3, stock actual 3 y recuadro amarillo *"Alerta de stock bajo"* |✅|
| P10 | Ingreso | Yerba / Sucursal Norte → Registrar ingreso. Cantidad `10`, motivo *Compra a proveedor* | Movimiento INGRESO de 10, stock actual 13, **sin** alerta |✅|

## 4. Transferencias (CU11)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P11 | Destinos posibles | Yerba / Central → Transferir | El desplegable ofrece solo *Sucursal Norte (tiene 13)* y *Sucursal Sur (tiene 14)* |✅|
| P12 | Más de lo que hay | Destino Sucursal Sur, cantidad `999` | *"Stock insuficiente en Central: disponible 20, solicitado 999"* | |
| P13 | Transferencia correcta | Destino Sucursal Sur, cantidad `5` | Movimiento EGRESO con motivo *"Transferencia a Sucursal Sur"*. En Stock: yerba Central 15 y Sur 19 (el total no cambió) |✅|

## 5. Alertas (CU7) e historial (CU8)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P14 | Alerta pendiente | Abrir Alertas | Aparece Yerba 1 kg / Sucursal Norte: stock al momento **3**, stock actual **13**, mínimo 3 |✅|
| P15 | Atender la alerta | Marcar como atendida | Mensaje verde y la fila desaparece. Si no hay otras: *"No hay alertas pendientes."* |✅|
| P16 | Historial completo | Abrir Historial | 4 movimientos, el más nuevo arriba: los dos de la transferencia, el ingreso y el egreso |✅|
| P17 | Filtro por tipo | Elegir tipo *INGRESO* | Se filtra solo: 2 movimientos (la compra y la entrada de la transferencia) |✅|
| P18 | Fechas al revés | Desde = hoy, Hasta = ayer | *"La fecha desde no puede ser posterior a la fecha hasta"* |✅|

## 6. Productos (CU5)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P19 | Código repetido | Productos → Nuevo producto. Código `alm-001`, nombre `Prueba`, categoría Almacén | *"Ya existe un producto con el código ALM-001"* |✅|
| P20 | Alta | Código `alm-005`, nombre `Polenta 500 g`, categoría Almacén | *"Producto ALM-005 creado"*. En la tabla figura como `ALM-005` |✅|
| P21 | Editar | Editar ALM-005: el código no se puede modificar. Cambiar el nombre a `Polenta 1 kg` | *"Producto ALM-005 actualizado"* |✅|
| P22 | Asignar a un depósito | ALM-005 → Depósitos → Sucursal Norte, mínimo `5` → Asignar | *"Asignado a Sucursal Norte"*, con cantidad 0. En Stock aparece resaltado (0 ≤ 5): ahora hay *23 resultados* |✅|
| P23 | Baja con stock (RN4) | Dar de baja ALM-001 | *"No se puede dar de baja ALM-001: todavía tiene stock en algún depósito"* |✅|
| P24 | Baja sin stock | Dar de baja ALM-005 | Queda *Inactivo* y ya no aparece en Stock |✅|

## 7. Categorías (CU4) y depósitos (CU10)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P25 | Categoría repetida | Nueva categoría `bebidas` | *"Ya existe una categoría llamada Bebidas"* |✅|
| P26 | Alta de categoría | Nueva categoría `Congelados` | Se crea y aparece en el desplegable de Nuevo producto |✅|
| P27 | Eliminar con productos | Eliminar Almacén | *"No se puede eliminar Almacén: tiene productos asociados"* |✅|
| P28 | Eliminar vacía | Eliminar Congelados | *"Categoría Congelados eliminada"* |✅|
| P29 | Alta de depósito | Nuevo depósito `Sucursal Oeste`, sin dirección | Se crea, con `-` en la dirección |✅|
| P30 | Baja de depósito con stock | Dar de baja Central | *"No se puede dar de baja Central: todavía tiene stock"* | ✅|
| P31 | Baja de depósito vacío | Dar de baja Sucursal Oeste | Queda *Inactivo* y no aparece en el filtro de Stock |✅ |

## 8. Usuarios y permisos (CU12)

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P32 | Contraseña corta | Usuarios → Nuevo usuario: `maria`, contraseña `123` | *"La contraseña debe tener entre 8 y 72 caracteres"* |✅|
| P33 | Alta correcta | `maria`, contraseña `maria12345`, rol OPERADOR | *"Usuario maria creado"* |✅|
| P34 | Desactivarse a sí mismo | Desactivar `admin` | *"No podés desactivar tu propio usuario"* |✅|
| P35 | Usuario desactivado | Desactivar `maria` → Salir → ingresar como `maria` | *"Usuario o contraseña incorrectos."* |✅|
| P36 | Menú del operador | Ingresar como `operador` / `operador123` | La barra muestra solo Stock, Alertas e Historial |✅ |
| P37 | Permiso en el servidor | Como operador, escribir en la barra de direcciones `localhost:8080/usuarios` | *"No tenés permiso"* |✅|
| P38 | El operador trabaja con el stock | Como operador, registrar un egreso de 1 unidad de cualquier producto | Se registra normalmente |✅|

## 9. Errores, sesión y persistencia

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P39 | Dato inexistente | Escribir `localhost:8080/movimientos/999` | Página propia *"No encontramos lo que buscás"* con *"El movimiento no existe"*, sin detalles técnicos |✅|
| P40 | Cerrar sesión | Salir | Login con *"Cerraste sesión."* |✅|
| P41 | Sin sesión | Escribir `localhost:8080/stock` | Redirige al login |✅|
| P42 | Los datos se conservan | Cerrar la aplicación y volver a abrirla. Ingresar como admin | Siguen los movimientos, ALM-005, Sucursal Oeste y el usuario maria |✅|

## 10. Paquete para Windows

| ID | Caso | Pasos | Resultado esperado | Obtenido |
|---|---|---|---|---|
| P43 | Arranca con su propio Java | Arrancar el paquete (ver README) | En la consola: *The following 1 profile is active: "demo"* y *Started ControlStockApplication*, sin líneas `Hibernate:` |✅ 
| P44 | Datos en la carpeta del usuario | Abrir `%USERPROFILE%\ControlStock` | Existe `stockdb.mv.db` |✅ |
| P45 | Primer arranque con datos de demostración | Con esa carpeta borrada, arrancar | Stock muestra los 22 resultados iniciales y se puede ingresar con `admin` y `operador` |✅ |

## Resultado

| Total | ✅ | ❌ |
|---|---|---|
| 45 |45 |0|

