package com.example.demo.Controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Model.TipoUsuario;
import com.example.demo.Model.UsuarioModel;
import com.example.demo.Repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import jakarta.servlet.http.HttpSession;

@Controller
public class UsuariosController extends SessionController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/formularioUsuarios")
    public String mostrarFormularioYListado(
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String searchTerm,
            Model model, 
            HttpSession session) {

        if (!sesionAdminOAsesor(session, model)) {
            return "redirect:/login";
        }

        // Configurar la paginación (25 elementos por página)
        PageRequest pageable = PageRequest.of(page, 25, Sort.by("id"));
        
        // Obtener la página actual de usuarios según el término de búsqueda
        Page<UsuarioModel> pageUsuarios;
        
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            try {
                // Intentar convertir el término de búsqueda a Long para buscar por ID
                Long searchId = Long.parseLong(searchTerm.trim());
                pageUsuarios = usuarioRepository.findByIdOrEmail(searchId, searchTerm, pageable);
            } catch (NumberFormatException e) {
                // Si no es un número, buscar solo por email
                pageUsuarios = usuarioRepository.findByEmailContaining(searchTerm.trim(), pageable);
            }
            model.addAttribute("searchTerm", searchTerm);
        } else {
            pageUsuarios = usuarioRepository.findAll(pageable);
        }

        UsuarioModel usuario;
        if (id != null) {
            usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        } else {
            usuario = new UsuarioModel();
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("usuarios", pageUsuarios.getContent());
        model.addAttribute("tiposUsuario", TipoUsuario.values());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageUsuarios.getTotalPages());
        model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());

        return "formularioUsuarios";
    }

    @PostMapping("/agregarUsuario")
    public String agregarUsuario(@ModelAttribute UsuarioModel usuario) {
        usuarioRepository.save(usuario);
        return "redirect:/formularioUsuarios";
    }

    @GetMapping("/formularioEdit2/{id}")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model) {
        UsuarioModel usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        return "redirect:/formularioUsuarios";
    }

    @PostMapping("/editarUsuario")
    public String editarUsuario(@ModelAttribute UsuarioModel usuario) {
        usuarioRepository.save(usuario);
        return "redirect:/formularioUsuarios";
    }

    @PostMapping("/eliminarUsuario/{id}")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioRepository.deleteById(id);
        return "redirect:/formularioUsuarios";
    }
}
