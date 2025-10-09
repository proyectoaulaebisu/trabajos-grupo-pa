package com.example.demo.Controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Model.UsuarioModel;
import com.example.demo.Model.TipoUsuario;
import com.example.demo.Repository.UsuarioRepository;

import org.springframework.security.crypto.bcrypt.BCrypt;

@Controller
public class UsuariosController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ------------------- FORMULARIO Y LISTADO -------------------
    @GetMapping("/formularioUsuarios")
    @PreAuthorize("hasRole('Administrador')")
    public String mostrarFormularioYListado(
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String searchTerm,
            Model model) {

        PageRequest pageable = PageRequest.of(page, 25, Sort.by("id"));
        Page<UsuarioModel> pageUsuarios;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            try {
                Long searchId = Long.parseLong(searchTerm.trim());
                pageUsuarios = usuarioRepository.findByIdOrEmail(searchId, searchTerm, pageable);
            } catch (NumberFormatException e) {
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

    // ------------------- AGREGAR USUARIO -------------------
    @PostMapping("/agregarUsuario")
    @PreAuthorize("hasRole('Administrador')")
    public String agregarUsuario(@ModelAttribute UsuarioModel usuario) {

        if (usuario.getContrasena() != null && !usuario.getContrasena().isEmpty()) {
            String contrasenaEncriptada = BCrypt.hashpw(usuario.getContrasena(), BCrypt.gensalt());
            usuario.setContrasena_enc(contrasenaEncriptada);
        } else {
            throw new RuntimeException("La contraseña no puede estar vacía");
        }

        usuarioRepository.save(usuario);
        return "redirect:/formularioUsuarios";
    }

    // ------------------- FORMULARIO EDICIÓN -------------------
    @GetMapping("/formularioEdit2/{id}")
    @PreAuthorize("hasRole('Administrador')")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model) {
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        model.addAttribute("tiposUsuario", TipoUsuario.values());
        return "formularioUsuarios"; // Devolver la vista directamente
    }

    // ------------------- EDITAR USUARIO -------------------
    @PostMapping("/editarUsuario")
    @PreAuthorize("hasRole('Administrador')")
    public String editarUsuario(@ModelAttribute UsuarioModel usuario) {

        UsuarioModel usuarioExistente = usuarioRepository.findById(usuario.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar los campos básicos
        usuarioExistente.setNombre(usuario.getNombre());
        usuarioExistente.setFecha_nac(usuario.getFecha_nac());
        usuarioExistente.setEmail(usuario.getEmail());
        usuarioExistente.setUsrTipo(usuario.getUsrTipo());

        // Actualizar contraseña solo si se envió nueva
        if (usuario.getContrasena() != null && !usuario.getContrasena().isEmpty()) {
            String contrasenaEncriptada = BCrypt.hashpw(usuario.getContrasena(), BCrypt.gensalt());
            usuarioExistente.setContrasena_enc(contrasenaEncriptada);
        }

        usuarioRepository.save(usuarioExistente);
        return "redirect:/formularioUsuarios";
    }

    // ------------------- ELIMINAR USUARIO -------------------
    @PostMapping("/eliminarUsuario/{id}")
    @PreAuthorize("hasRole('Administrador')")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioRepository.deleteById(id);
        return "redirect:/formularioUsuarios";
    }
}
