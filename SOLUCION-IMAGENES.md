# 🖼️ SOLUCIÓN PROBLEMA DE IMÁGENES - EBISU

## 🔍 **Problema Identificado**

Las imágenes de los productos no se mostraban porque había **inconsistencias** en cómo se manejaban las URLs de las imágenes:

### ❌ **Antes (Problemas)**:
1. **FileStorageService** guardaba imágenes en `/uploads/filename.jpg`
2. **formularioRopa.html** JavaScript generaba URLs como `img/ImgProductos/producto_timestamp.extension`
3. **carrito.html** intentaba cargar desde `'/img/ImgProductos/' + imagenUrl`
4. **WebConfig** solo servía `/uploads/` pero no `/img/ImgProductos/`

## ✅ **Solución Implementada**

### 1. **WebConfig.java - Mapeo de Recursos Mejorado**
```java
@Override
public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
    Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

    // Mapeo principal para uploads
    registry.addResourceHandler("/uploads/**")
            .addResourceLocations("file:" + uploadPath + "/");

    // 🆕 Mapeo adicional para compatibilidad con URLs antiguas
    registry.addResourceHandler("/img/ImgProductos/**")
            .addResourceLocations("file:" + uploadPath + "/")
            .addResourceLocations("classpath:/static/img/ImgProductos/");

    // Recursos estáticos normales
    registry.addResourceHandler("/img/**")
            .addResourceLocations("classpath:/static/img/");
}
```

### 2. **FileStorageService.java - Nombres Consistentes**
```java
public String saveFile(MultipartFile file) throws IOException {
    // Generar nombre único para el archivo
    String timestamp = String.valueOf(System.currentTimeMillis());
    String fileName = "producto_" + timestamp + extension;
    
    // Guardar en directorio configurado
    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

    // Retornar URL compatible
    return "/uploads/" + fileName;
}
```

### 3. **carrito.html - Carga Directa de URLs**
```html
<!-- ✅ DESPUÉS -->
<img th:src="${item.producto.imagenUrl != null ? item.producto.imagenUrl : '/img/imgDefecto.png'}" 
     th:alt="${item.producto.nombre}" 
     onerror="this.src='/img/imgDefecto.png'">

<!-- ❌ ANTES -->
<img th:src="@{'/img/ImgProductos/' + ${item.producto.imagenUrl}}"
```

### 4. **formularioRopa.html - Vista Previa Mejorada**
```javascript
// ✅ DESPUÉS - No genera URL falsa, deja que el backend la maneje
reader.onload = function (e) {
    preview.innerHTML = `<img src="${e.target.result}" class="preview-image" />`;
    imagenUrlInput.value = 'temp_preview'; // Temporal hasta subir
    
    preview.innerHTML += `
    <div class="image-info">
        <p style="color: #28a745;">✓ Imagen lista para subir</p>
    </div>`;
}
```

## 🔄 **Flujo de Imágenes Corregido**

### **Subir Nueva Imagen:**
1. Usuario selecciona imagen en formulario → Vista previa local
2. Al submit → `FileStorageService.saveFile()` → Guarda en `/uploads/producto_123456.jpg`
3. Retorna URL `/uploads/producto_123456.jpg` → Se guarda en BD
4. En vistas → Thymeleaf usa directamente `${producto.imagenUrl}`

### **Compatibilidad con Imágenes Existentes:**
1. URLs antiguas como `img/ImgProductos/producto_123.jpg` → Siguen funcionando
2. WebConfig mapea `/img/ImgProductos/` → Busca en uploads Y en static
3. Imágenes estáticas en `src/main/resources/static/img/ImgProductos/` → Funcionan
4. Fallback a `/img/imgDefecto.png` → Siempre disponible

## 🗂️ **Estructura de Archivos**

```
proyecto/
├── src/main/resources/
│   └── static/img/
│       ├── imgDefecto.png              # ✅ Imagen por defecto
│       └── ImgProductos/               # ✅ Imágenes estáticas
│           └── producto_test.png       # ✅ Para pruebas
├── uploads/                            # ✅ Carpeta dinámica (se crea automáticamente)
│   └── producto_timestamp.jpg         # ✅ Imágenes subidas por usuarios
└── WebConfig.java                      # ✅ Mapeo de ambas rutas
```

## 🚀 **Configuración para Cualquier PC**

### **application.properties:**
```properties
# Directorio de uploads - SE CREA AUTOMÁTICAMENTE
app.upload.dir=${user.home}/ebisu/uploads

# Configuración de archivos
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

### **URLs que Funcionan:**
- ✅ `/uploads/producto_123456.jpg` (nuevas)
- ✅ `/img/ImgProductos/producto_test.png` (compatibilidad)
- ✅ `/img/imgDefecto.png` (fallback)

## 🔧 **Verificación**

### **1. Comprobar Configuración:**
```bash
# Verificar que el directorio se crea automáticamente
# Windows: C:/Users/[usuario]/ebisu/uploads
# Linux/Mac: /home/[usuario]/ebisu/uploads
```

### **2. Probar URLs:**
- http://localhost:8081/img/imgDefecto.png
- http://localhost:8081/img/ImgProductos/producto_test.png
- http://localhost:8081/uploads/[archivo_subido]

### **3. Funcionalidades:**
- ✅ Carrito muestra imágenes de productos
- ✅ Catálogo muestra imágenes de productos
- ✅ Formulario permite subir nuevas imágenes
- ✅ Fallback a imagen por defecto funciona

## 🎯 **Beneficios de la Solución**

1. **✅ Compatibilidad Total**: Funciona con URLs antiguas y nuevas
2. **✅ Configuración Flexible**: Se adapta a cualquier PC automáticamente
3. **✅ Fallback Robusto**: Siempre muestra algo (imagen por defecto)
4. **✅ Escalable**: Fácil agregar más tipos de imágenes
5. **✅ Mantenible**: Configuración centralizada en WebConfig

---

## 📝 **Notas Técnicas**

- **Security**: Spring Security permite acceso a `/img/**` y `/uploads/**`
- **Performance**: Archivos servidos directamente por Spring (no base64)
- **Storage**: Imágenes fuera del JAR para persistencia
- **Naming**: Timestamps únicos evitan conflictos de nombres

✅ **¡Las imágenes ahora funcionan en cualquier PC!**