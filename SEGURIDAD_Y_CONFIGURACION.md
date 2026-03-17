# 🔒 Guía de Configuración Segura - Ebisu's E-commerce

## ⚠️ CAMBIOS DE SEGURIDAD CRÍTICOS

Se han realizan importantes mejoras de seguridad. **LEE ESTO ANTES DE EJECUTAR EL PROYECTO**.

---

## 📋 Cambios Realizados

### ✅ 1. **Credenciales Removidas del Código** (P0 - CRÍTICO)

**ANTES:** Las credenciales estaban hardcodeadas en `application.properties`
```properties
# ❌ YA NO - ESTABA PELIGROSO
spring.datasource.password=SuperUser1
spring.security.oauth2.client.registration.google.client-secret=GOCSPX-vAPqX5P...
```

**AHORA:** Se usan variables de entorno
```properties
# ✅ SEGURO - Usa variables de entorno
spring.datasource.password=${DB_PASSWORD}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
```

### ✅ 2. **FileStorageService - Validaciones de Seguridad**
- ✓ Validación de tipos MIME (solo imágenes permitidas)
- ✓ Validación de tamaño máximo de archivo
- ✓ Protección contra Path Traversal attacks
- ✓ Extensiones bloqueadas (`.exe`, `.jar`, `.php`, etc.)
- ✓ Uso de UUID para nombres de archivo (más seguro que timestamp)

### ✅ 3. **GlobalExceptionHandler**
- ✓ Manejo centralizado de excepciones
- ✓ Mensajes de error seguros (no expone detalles internos)
- ✓ Logging de todos los errores para debugging

### ✅ 4. **Logging Completo**
- ✓ VentaService: logs de transacciones críticas
- ✓ FileStorageService: logs de uploads
- ✓ ProductoController: logs de operaciones CRUD
- ✓ DataLoader: logs de inicialización

### ✅ 5. **ValidationService**
- ✓ Validaciones centralizadas de formularios
- ✓ Validación de emails
- ✓ Validación de contraseñas fuertes
- ✓ Validación de cantidades y stock

### ✅ 6. **DataLoader - Bug Arreglado**
- ✓ **Antes:** se generaban 0 productos (`generarProductos(0)`)
- ✓ **Ahora:** se generan 50 productos auténticos

---

## 🔧 CONFIGURACIÓN INICIAL (OBLIGATORIO)

### Paso 1: Crear archivo `.env` en la raíz del proyecto

```bash
# En Windows (PowerShell)
Copy-Item .env.example .env
```

```bash
# En Linux/Mac
cp .env.example .env
```

### Paso 2: Editar `.env` y agregar tus credenciales

**`c:\...\trabajos-grupo-pa\.env`**
```properties
# BASE DE DATOS
DB_URL=jdbc:sqlserver://tu-servidor.database.windows.net:1433;database=tu-bd;encrypt=true;trustServerCertificate=false;
DB_USERNAME=tu-usuario
DB_PASSWORD=tu-contraseña-super-segura

# OAUTH2 - Google
GOOGLE_CLIENT_ID=tu-id-de-google.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=tu-google-secret-aqui

# OAUTH2 - GitHub
GITHUB_CLIENT_ID=tu-github-client-id
GITHUB_CLIENT_SECRET=tu-github-secret-aqui

# OTROS
SERVER_PORT=8080
UPLOAD_DIR=uploads
```

### Paso 3: Verificar que `.env` está en `.gitignore`

```bash
# Verificar
cat .gitignore | grep -i "\.env"
```

**Salida esperada:**
```
.env
.env.local
.env.*.local
```

---

## 🚀 Ejecutar con Variables de Entorno

### **En Windows (PowerShell):**

```powershell
# Cargar variables de .env
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^=]+)=(.*)$') {
        $env:$matches[1] = $matches[2]
    }
}

# Ejecutar Maven
mvn spring-boot:run
```

### **En Linux/Mac:**

```bash
# Cargar variables y ejecutar
export $(cat .env | xargs)
mvn spring-boot:run
```

### **Con Docker Compose:**

```bash
docker-compose up
# Las variables se cargan automáticamente del .env
```

---

## ✅ Checklist de Seguridad

- [ ] ✓ He creado un archivo `.env` en la raíz
- [ ] ✓ He agregado las credenciales reales en `.env`
- [ ] ✓ Verificar que `.env` NO está en Git: `git status | grep .env`
- [ ] ✓ He regenerado los OAuth2 secrets en Google y GitHub
- [ ] ✓ Las URLs de la BD están correctas
- [ ] ✓ Cambié la contraseña de SQL Server en Azure
- [ ] ✓ Probé ejecutar la app localmente

---

## 📊 Mejoras Implementadas

| Área | Cambio | Beneficio |
|------|--------|-----------|
| **Seguridad** | Credenciales en variables de entorno | Previene exposición accidental |
| **Uploads** | Validación MIME + Path Traversal | Previene ataques de archivo malicioso |
| **Errores** | GlobalExceptionHandler | Manejo seguro y consistente |
| **Logging** | Logs en servicios críticos | Debugging y auditoría |
| **Validaciones** | ValidationService centralizado | Consistencia en reglas de negocio |
| **Data** | DataLoader con cantidad real | Base de datos poblada correctamente |

---

## 🚨 Problemas Pendientes (Para futuro)

- [ ] Agregar tests unitarios (JUnit 5)
- [ ] Optimizar N+1 queries
- [ ] Separar backend (REST API) de frontend (SPA)
- [ ] Agregar rate limiting
- [ ] Implementar JWT tokens para APIs

---

## 📞 Soporte

Si hay problemas con variables de entorno:

1. Verificar que `.env` exista en la raíz
2. Verificar permisos de lectura del archivo
3. Revisar logs: `logs/application.log`
4. Buscar en Google: "Spring Boot environment variables"

---

**Última actualización:** Marzo 2026  
**Estado:** ✅ Seguridad P0 implementada
