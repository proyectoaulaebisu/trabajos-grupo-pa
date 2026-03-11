# Guía de Uso: Editar Estado de Pedidos

## ¿Qué cambió?

En la vista de **Gestión de Pedidos** (accessible desde el panel admin), el botón de **Editar** ahora permite cambiar el estado de los pedidos de forma interactiva.

## Cómo usar:

1. **Accede a Gestión de Pedidos**
   - Ve al Panel Admin
   - Haz clic en "Gestión de Pedidos"

2. **Haz clic en el botón Editar** (icono de lápiz)
   - Se abrirá un modal con un formulario

3. **Selecciona el nuevo estado**
   - Elige uno de los estados disponibles:
     - **Pendiente**: Recibido, esperando confirmación
     - **Confirmado**: Admin ha confirmado y está preparando el envío
     - **En Preparación**: Preparando el envío
     - **Enviado**: El paquete ha salido del almacén
     - **Entregado**: El cliente ha recibido el pedido
     - **Cancelado**: El pedido fue cancelado
     - **Devuelto**: El pedido fue devuelto

4. **Opcionalmente, establece una fecha**
   - Para los estados "Enviado" y "Entregado", se mostrará
     un campo de fecha/hora
   - Puedes dejar en blanco para usar la fecha/hora actual

5. **Haz clic en "Guardar"**
   - El estado se actualizará
   - La tabla se refrescará automáticamente

## Validaciones del Sistema:

- Un pedido entregado solo puede cambiar a "Devuelto"
- Los cambios se guardan en la base de datos automáticamente
- Se registran las fechas de envío y entrega

## Campos de la Aplicación Updated:

### HTML (pedidos.html)
- Agregado modal con formulario
- Botón ahora pasa el ventaId

### Java (VentaController.java)
- Mejorados contadores de pedidos

### CSS (Admin.css)
- Estilos para el modal
- Animaciones suaves

### JavaScript (pedidos.html)
- Manejo de modal
- Comunicación con backend
- Validaciones en cliente
