package com.example.demo.Service;

import com.example.demo.DTO.ProductoFormDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Servicio centralizado para validaciones de negocio
 */
@Service
public class ValidationService {

    private static final Logger logger = LoggerFactory.getLogger(ValidationService.class);

    /**
     * Valida un formulario de producto
     */
    public void validateProductoForm(ProductoFormDTO productoForm) {
        // Validar nombre
        if (productoForm.getNombre() == null || productoForm.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es requerido");
        }
        
        if (productoForm.getNombre().length() > 255) {
            throw new IllegalArgumentException("El nombre del producto no puede exceder 255 caracteres");
        }

        // Validar precio
        if (productoForm.getPrecio() == null || productoForm.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }

        if (productoForm.getPrecio() > 100_000_000) {
            throw new IllegalArgumentException("El precio excede el límite permitido");
        }

        // Validar categoría
        if (productoForm.getCategoria() == null || productoForm.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría es requerida");
        }

        logger.info("Producto validado correctamente: {}", productoForm.getNombre());
    }

    /**
     * Valida que un email sea válido
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailRegex = "^[^@]+@[^@]+\\.[^@]+$";
        return email.matches(emailRegex);
    }

    /**
     * Valida que una contraseña sea fuerte
     */
    public void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("La contraseña debe contener al menos una mayúscula");
        }

        if (!password.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("La contraseña debe contener al menos un número");
        }

        logger.info("Contraseña validada correctamente");
    }

    /**
     * Valida que una cadena no sea nulla ni vacía
     */
    public boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Valida cantidad y stock
     */
    public void validateQuantity(int quantity, int availableStock) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        if (quantity > availableStock) {
            throw new IllegalArgumentException(
                String.format("Solo hay %d unidades disponibles", availableStock)
            );
        }
    }

    /**
     * Valida el rango de precios para descuentos
     */
    public void validatePriceRange(double minPrice, double maxPrice) {
        if (minPrice < 0 || maxPrice < 0) {
            throw new IllegalArgumentException("Los precios no pueden ser negativos");
        }

        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor al máximo");
        }
    }
}
