# 📦 Configuración de Cloudinary para Production (Railway)

## 🎯 Resumen

Cloudinary se ha integrado para reemplazar almacenamiento local de imágenes en **producción (Railway)**. En desarrollo, se usa almacenamiento local.

## 🚀 Pasos para Configurar Cloudinary

### 1️⃣ Crear Cuenta en Cloudinary

1. Ir a [cloudinary.com](https://cloudinary.com)
2. Hacer clic en **"Sign Up Free"**
3. Completar registro (email, contraseña, nombre)
4. Confirmar email

### 2️⃣ Obtener Credenciales

1. Acceder al Dashboard en [https://console.cloudinary.com/](https://console.cloudinary.com/)
2. En la sección superior, verás:
   - **Cloud Name** (nombre único)
   - **API Key** (ID público)
   - **API Secret** (clave privada)

⚠️ **NUNCA** compartir o commitear el `API Secret` en el repositorio.

### 3️⃣ Configuración Local (Desarrollo)

**En `src/main/resources/application.properties`:**

```properties
# Usa almacenamiento local en desarrollo
app.storage.type=local
app.cloudinary.enabled=false
```

### 4️⃣ Configuración Railway (Producción)

En **Railway Dashboard**, agregar estas variables de entorno:

```env
# Habilitar Cloudinary
STORAGE_TYPE=cloudinary
CLOUDINARY_ENABLED=true
CLOUDINARY_CLOUD_NAME=tu_cloud_name_aqui
CLOUDINARY_API_KEY=tu_api_key_aqui
CLOUDINARY_API_SECRET=tu_api_secret_aqui
```

**Pasos en Railway:**
1. Ir a tu proyecto en Railway
2. Pestaña **Variables**
3. Agregar cada variable de arriba
4. Hacer redeploy: `railway up` o usar el botón Deploy en la UI

### 5️⃣ Test Local con Cloudinary (Opcional)

Para probar Cloudinary localmente:

```properties
app.storage.type=cloudinary
app.cloudinary.enabled=true
CLOUDINARY_CLOUD_NAME=tu_cloud_name
CLOUDINARY_API_KEY=tu_api_key
CLOUDINARY_API_SECRET=tu_api_secret
```

## 📊 Flujo de Funcionamiento

```
Usuario sube imagen
    ↓
Spring Controller recibe MultipartFile
    ↓
StorageService (inyectado)
    ↓
¿Está configurado Cloudinary? 
    💾 Local (desarrollo/testing) → /uploads/uuid.jpg
    ☁️ Cloudinary (producción) → https://res.cloudinary.com/...
    ↓
URL guardada en base de datos (DB)
    ↓
HTML/Thymeleaf renderiza: <img src="url_guardada">
```

## 🔄 Cambiar Entre Local y Cloudinary

### Sin redeploy (para testing):

1. Modificar `src/main/resources/application.properties`
2. Cambiar `app.storage.type=local` o `app.storage.type=cloudinary`
3. Reiniciar aplicación

### En Railway:

1. Cambiar variable `STORAGE_TYPE` en Railway Dashboard
2. Hacer redeploy
3. Las imágenes nuevas se guardarán en Cloudinary
4. Las imágenes antiguas seguirán funcionando si están en BD

## ✨ Ventajas de Cloudinary

✅ **Almacenamiento persistente** - No se pierden al redeploy  
✅ **CDN incluido** - Imágenes servidas rápido globalmente  
✅ **Optimización automática** - Redimensiona según dispositivo  
✅ **Transformaciones** - Crop, resize, filtros sin código extra  
✅ **Free tier generous** - 25GB gratis  
✅ **Zero infra** - Sin administrar servidores  

## 🆘 Troubleshooting

### ❌ "Cloudinary credentials are not properly configured"

**Causa:** Variables de entorno no establecidas correctamente

**Solución:**
```bash
# Verifica variables en Railway Dashboard
# Asegúrate de:
# 1. Que CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, CLOUDINARY_API_SECRET estén presentes
# 2. Que CLOUDINARY_ENABLED=true
# 3. Hacer redeploy después de cambios
```

### ❌ "El archivo es demasiado grande"

**Límite actual:** 5MB (configurable en `app.upload.max-file-size-kb`)

**Solución:** Aumentar en `application.properties`:
```properties
app.upload.max-file-size-kb=10240  # 10MB
```

### ❌ Imágenes se ven en desarrollo pero no en producción

**Causa:** STORAGE_TYPE no está configurado como `cloudinary` en Railway

**Solución:**
1. Verificar `STORAGE_TYPE=cloudinary` en Railway Dashboard
2. Verificar credenciales de Cloudinary
3. Ver logs: `railway logs`

### ✅ Imágenes funcionan pero lentamente

- Railway ejecuta validación local → Cloudinary (normal)
- Una vez en Cloudinary, se sirven desde CDN (rápido)
- Primera carga puede tardar, cachés posteriores son inmediatas

## 📝 Archivos Modificados

- `pom.xml` - Agregada dependencia cloudinary-http44
- `src/main/resources/application.properties` - Agregada configuración Cloudinary
- `src/main/java/com/example/demo/Service/CloudinaryStorageService.java` - Nuevo servicio
- `src/main/java/com/example/demo/Configuration/StorageConfiguration.java` - Bean di

namico
- `src/main/java/com/example/demo/Configuration/StorageService.java` - Interfaz común
- `src/main/java/com/example/demo/Configuration/StorageServiceImpl.java` - Implementación

## 🔗 Recursos Útiles

- [Cloudinary Dashboard](https://console.cloudinary.com/)
- [Cloudinary Free Plan](https://cloudinary.com/pricing)
- [Documentación Java SDK](https://cloudinary.com/documentation/java_integration)
- [Railway Env Variables](https://docs.railway.app/reference/variables)

---

**Nota:** FileStorageService sigue disponible para desarrollo local. StorageService actúa como adapter que elige automáticamente entre ambos basado en `app.storage.type`.
