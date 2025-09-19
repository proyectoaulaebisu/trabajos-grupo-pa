# Ebisu - Sis### ProductoTallaModel**: 
  - Gestiona el inventario por talla de manera independiente
  - Atributos: producto, talla, cantidad
  - Relación Many-to-One con ProductoModel
  - Validación de stock a nivel de talla específica de Gestión de Tienda de Ropa

## Descripción General
Ebisu es un sistema de gestión para tienda de ropa que maneja inventario con múltiples tallas, carrito de compras, y gestión de usuarios. El sistema está construido con Spring Boot y utiliza una base de datos MySQL.

## Estructura del Proyecto

### Modelos (Model)
- **ProductoModel**: 
  - Representa los productos de la tienda
  - Atributos: código, nombre, precio, categoría, imagen
  - Maneja múltiples tallas a través de ProductoTallaModel
  
- **ProductoTallaModel**: 
  - Gestiona el inventario por talla
  - Atributos: producto, talla, cantidad
  - Relación Many-to-One con ProductoModel

- **CarritoModel**:
  - Maneja el carrito de compras de cada cliente
  - Atributos: cliente, productos (CarritoProductoModel), costoTotal
  
- **CarritoProductoModel**:
  - Representa productos en el carrito
  - Atributos: carrito, producto, talla, cantidad

- **ClientesModel**:
  - Información de clientes registrados
  - Atributos: datos personales, carrito asociado

- **UsuarioModel**:
  - Personal administrativo y empleados
  - Atributos: credenciales, tipo (ADMIN, ASESOR)

### DTOs (Data Transfer Objects)
- **ProductoFormDTO**:
  - Facilita la creación/edición de productos
  - Maneja el mapeo de tallas y cantidades
  
- **ProductoDTO**:
  - Representa productos con sus tallas disponibles
  - Usado en la vista de catálogo

### Servicios (Service)
- **FileStorageService**:
  - Gestiona el almacenamiento de imágenes de productos
  - Maneja la carga y recuperación de archivos
  - Optimización y validación de imágenes
  - Gestión de directorios por categoría
  
- **ProductoService**:
  - Lógica de negocio para productos y stock
  - Gestión transaccional del inventario (@Transactional)
  - Métodos para verificar disponibilidad de stock
  - Actualización atómica de cantidades
  - Validación de operaciones de stock
  - Notificaciones de stock bajo
  - Manejo de errores y excepciones específicas

### Controladores (Controller)
- **ProductoController**:
  - Gestión de productos (CRUD)
  - Manejo de inventario
  - Carga de imágenes
  
- **CarritoController**:
  - Gestión del carrito de compras
  - Agregar/eliminar productos
  - Actualizar cantidades
  
- **VentaController**:
  - Proceso de compra
  - Generación de facturas
  
- **LoginController**:
  - Autenticación de usuarios
  - Gestión de sesiones

### Configuración (Config)
- **WebConfig**:
  - Configuración de recursos estáticos
  - Manejo de rutas para imágenes

### Vistas (templates)
- **Menu_Inicio.html**: Catálogo principal de productos
- **formularioRopa.html**: Gestión de productos
- **reponer.html**: Reposición de inventario
- **carrito.html**: Vista del carrito de compras
- **factura.html**: Visualización de facturas

## Características Implementadas

### Sistema de Tallas
- Soporte para múltiples tallas por producto
- Control de inventario independiente por talla
- Validación de stock al agregar al carrito

### Gestión de Imágenes
- Almacenamiento dinámico de imágenes
- Validación de formatos (.jpg, .jpeg, .png, .webp)
- Previsualización en formularios

### Carrito de Compras
- Agregar productos con talla específica
- Actualizar cantidades
- Validación de stock disponible
- Cálculo automático de totales

### Sistema de Usuarios
- Roles diferenciados (ADMIN, ASESOR, CLIENTE)
- Control de acceso basado en roles
- Gestión de sesiones

## Configuración del Proyecto

### Base de Datos
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ebisubd
spring.datasource.username=root
spring.datasource.password=
```

### Archivos Estáticos
```properties
app.upload.dir=${user.home}/ebisu/uploads
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## Guía de Desarrollo

### Agregar Nueva Talla
1. Añadir el valor en TallaEnum
2. Actualizar formularios relevantes
3. Verificar validaciones en ProductoService

### Proceso de Venta
1. Cliente agrega productos al carrito
2. Sistema verifica stock disponible
3. Cliente procede al checkout
4. Sistema genera factura
5. Actualización automática de inventario

### Gestión de Imágenes
1. Imágenes se almacenan en directorio configurable
2. URLs relativas en base de datos
3. Servidas a través de WebConfig

## Mejoras Pendientes
1. Implementar sistema de pagos
2. Mejorar manejo de errores
3. Agregar notificaciones de stock bajo
4. Implementar sistema de devoluciones
5. Añadir filtros de búsqueda avanzada
6. Implementar sistema de comentarios y valoraciones

## Guía de Instalación
1. Clonar repositorio
2. Configurar base de datos MySQL
3. Configurar directorio de imágenes
4. Ejecutar `mvn spring-boot:run`
5. Acceder a http://localhost:8080

## Tecnologías Utilizadas
- Spring Boot 3.x
- MySQL
- Thymeleaf
- Bootstrap
- Font Awesome
- JPA/Hibernate