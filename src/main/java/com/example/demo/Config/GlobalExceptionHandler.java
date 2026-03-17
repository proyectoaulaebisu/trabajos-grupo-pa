package com.example.demo.Config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.time.LocalDateTime;

/**
 * Controlador global de excepciones
 * Centraliza el manejo de errores en toda la aplicación
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja excepciones de argumentos inválidos
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException e, RedirectAttributes redirectAttributes) {
        logger.warn("Argumento inválido: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/";
    }

    /**
     * Maneja excepciones de estado ilegal
     */
    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException e, RedirectAttributes redirectAttributes) {
        logger.warn("Estado ilegal: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/";
    }

    /**
     * Maneja excepciones de seguridad (archivos maliciosos, etc.)
     */
    @ExceptionHandler(SecurityException.class)
    public String handleSecurityException(SecurityException e, RedirectAttributes redirectAttributes) {
        logger.error("ALERTA DE SEGURIDAD: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", 
            "Ha ocurrido un problema de seguridad. Por favor, intenta de nuevo.");
        return "redirect:/";
    }

    /**
     * Maneja excepciones IO (problemas con archivos)
     */
    @ExceptionHandler(java.io.IOException.class)
    public String handleIOException(java.io.IOException e, RedirectAttributes redirectAttributes) {
        logger.error("Error de entrada/salida: ", e);
        redirectAttributes.addFlashAttribute("errorMessage", 
            "Ha ocurrido un error al procesar tu archivo. Por favor, intenta de nuevo.");
        return "redirect:/";
    }

    /**
     * Maneja recurso no encontrado
     */
    @ExceptionHandler(java.util.NoSuchElementException.class)
    public String handleNotFound(java.util.NoSuchElementException e, RedirectAttributes redirectAttributes) {
        logger.warn("Recurso no encontrado: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", "El recurso que buscas no existe.");
        return "redirect:/catalogo";
    }

    /**
     * Maneja excepciones genéricas (fallback)
     */
    @ExceptionHandler(Exception.class)
    public String handleGlobalException(Exception e, Model model) {
        logger.error("ERROR NO MANEJADO: ", e);
        
        model.addAttribute("error", true);
        model.addAttribute("errorMessage", "Ha ocurrido un error inesperado. Por favor, contacta al soporte.");
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("errorCode", "INTERNAL_ERROR");
        
        return "error";
    }
}
