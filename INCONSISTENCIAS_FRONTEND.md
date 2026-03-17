# 🎨 Inconsistencias del Frontend - EBISU

## ✅ Problemas Solucionados

### 1. **Acceso a "Mi Cuenta" para Admin/Asesor (CRÍTICO - RESUELTO)**
**Problema:** Los usuarios Admin y Asesor podían ver el botón/enlace de "Mi Perfil" pero al hacer clic los redirigía al login.

**Archivos afectados:**
- `carrito.html` (línea 35) - Icono de usuario sin restricción
- `detalleMiPedido.html` (líneas 344, 426) - Enlaces a perfil sin restricción
- `catalogo.html` (líneas 32-33) - Botón en modal sin restricción

**Solución aplicada:** Se agregó `sec:authorize="hasRole('Cliente')"` a todos los enlaces/botones de perfil para que solo sean visibles para clientes.

---

## 📋 Inconsistencias Encontradas (No Críticas)

### 1. **Duplicate Font Awesome CDN** ✅ RESUELTO
**Archivo:** `carrito.html` (líneas 12 y 15)
```html
<!-- Línea 12 -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

<!-- Línea 14 -->
<link rel="stylesheet" href="/css/visual-polish.css">

<!-- Línea 15 - DUPLICADO -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
```
**Impacto:** Carga innecesaria, máximo 2-3 KB extra.
**Solución:** ✅ Se eliminó la línea duplicada de Font Awesome.

---

### 2. **Inconsistencia en Navbar**
**Problema:** Existen dos sistemas de navegación diferentes dentro de los templates:

#### a) **Navbar Principal (header)**
Usado en `Menu_Inicio.html`
```html
<header>
    <nav class="header_nav">
```
Estilos: Main.css (líneas 100-180)

#### b) **Navbar Minimalista (navbar-scroll)**
Usado en: `catalogo.html`, `carrito.html`, `vistaAdmin.html`, `detalleMiPedido.html`
```html
<nav class="navbar-scroll visible" id="scrollNavbar">
```
Estilos: Main.css (líneas 180-220)

**Impacto:** Inconsistencia visual, código repetido, difícil mantenimiento.
**Recomendación:** Unificar a un único navbar y reutilizarlo con Thymeleaf fragments.

---

### 3. **Botones de Perfil en Catalogo.html sin Validación Backend** ✅ RESUELTO
**Archivo:** `catalogo.html` (línea 496-498), `ClientesController.java` (línea 159)

**Problema Original:** La restricción solo estaba en el HTML, pero si alguien manipulaba el navegador podía ir a `/perfil` siendo admin/asesor.

**Solución Implementada:** Se agregó validación robusta en el backend:
- Método `verPerfil()` valida que el usuario autenticado sea un Cliente
- Si no es Cliente (Admin/Asesor/No autenticado) → Redirige a `/login`
- Se documentó con comentarios claros en el código
- La validación `authUtils.getCliente(user)` solo retorna un cliente si existe en `ClientesRepository`

```java
/**
 * Muestra el perfil del cliente logueado.
 * Solo accesible para usuarios con rol CLIENT.
 * Si el usuario es Admin/Asesor o no autenticado, redirige al login.
 */
@GetMapping("/perfil")
public String verPerfil(@AuthenticationPrincipal Object user, Model model, HttpSession session) {
    ClientesModel cliente = authUtils.getCliente(user);
    
    if (cliente == null) {
        // El usuario no es cliente (puede ser Admin/Asesor o no autenticado)
        return "redirect:/login";
    }
    // ... resto del código
}
```

---

### 4. **Estilos Duplicados**
**Archivos:** `carrito.html`, `detalleMiPedido.html`, `formularioRopa.html`, etc.
```html
<link rel="stylesheet" href="/css/Main.css">
<link rel="stylesheet" href="/css/Admin.css">
```
**Problema:** Muchos templates cargan estilos que no necesitan.
**Impacto:** Carga más lenta, especialmente en conexiones lentas.
**Recomendación:** 
- Crear un `base.html` con estilos comunes
- Cargar estilos específicos solo cuando sea necesario

---
2
### 5. **Falta de Modal de Confirmación en Ciertas Acciones**
**Archivos:** No hay confirmación antes de:
- Eliminar productos (formularioRopa.html)
- Eliminar usuarios (formularioUsuarios.html)
- Reponer inventario (reponer.html)

**Recomendación:** Agregar modales de confirmación en acciones críticas.

---

### 6. **Tipografía Inconsistente**
**Problema:** Diferentes pesos de fuente entre secciones
- Hero en Menu_Inicio.html: `font-weight: bold; font-size: 3.6rem`
- Títulos en catalogo.html: `font-weight: 500; font-size: 2em`

**Recomendación:** Crear un sistema de tipografía consistente en CSS.

---

### 7. **Breadcrumbs No Funcional**
**Archivo:** `catalogo.html` (comentado)
```html
<!-- Breadcrumb -->
<!-- No hay implementación -->
```
**Recomendación:** Implementar o eliminar comentario.

---

### 8. **CSS de Admin No Cargado en perfilCliente.html**
**Archivo:** `perfilCliente.html` (línea 10)
```html
<link rel="stylesheet" href="/css/PerfilCliente.css">
```
Pero no existe en `/css/PerfilCliente.css` en el proyecto visible.
**Impacto:** Los estilos no se aplican correctamente.

---

## 📊 Resumen de Problemas

| Severidad | Tipo | Cantidad | Estado |
|-----------|------|----------|--------|
| ⚠️ CRÍTICO | Seguridad (Acceso a perfil) | 4 | ✅ **RESUELTO** |
| 🔴 ALTO | Validación backend | 1 | ✅ **RESUELTO** |
| 🟡 MEDIO | Duplicados de CSS/CDN | 2 | ✅ **1 RESUELTO** |
| 🟠 BAJO | Inconsistencias de estilos | 3 | ⏳ Pendiente |
| 🟢 BAJO | Documentación faltante | 1 | ⏳ Pendiente |

**Total Resuelto:** 6 problemas  
**Total Pendiente:** 4 problemas

---

## 🎯 Prioridades de Corrección

### Sprint Actual ✅ COMPLETADO
1. ✅ **Restringir acceso a perfil en frontend** - HECHO
2. ✅ **Agregar validación backend en `/perfil`** - HECHO  
3. ✅ **Remover duplicados de Font Awesome** - HECHO

### Sprint Siguiente
4. Unificar navbar entre templates (consolidar 2 sistemas en 1)
5. Crear base.html con Thymeleaf fragments para reutilización
6. Cambiar a CSS correcto para perfilCliente.html

### Mejoras Futuras
7. Agregar modales de confirmación en acciones críticas (eliminar, etc)
8. Sistema de tipografía consistente entre secciones
9. Implementar Breadcrumbs funcional en catalogo

