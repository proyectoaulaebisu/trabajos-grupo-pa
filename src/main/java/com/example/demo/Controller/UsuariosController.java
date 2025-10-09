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

import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.TipoUsuario;
import com.example.demo.Repository.ClientesRepository;

@Controller
public class UsuariosController {

    @Autowired
    private ClientesRepository clientesRepository;

    // ------------------- FORMULARIO Y LISTADO -------------------
    @GetMapping("/formularioUsuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioYListado(
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String searchTerm,
            Model model) {

        // Configurar la paginación (25 elementos por página)
        PageRequest pageable = PageRequest.of(page, 25, Sort.by("id"));

        // Obtener la página actual de usuarios según el término de búsqueda
        Page<ClientesModel> pageClientes;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            try {
                Long searchId = Long.parseLong(searchTerm.trim());
                pageClientes = clientesRepository.findByIdOrEmail(searchId, searchTerm, pageable);
            } catch (NumberFormatException e) {
                pageClientes = clientesRepository.findByEmailContaining(searchTerm.trim(), pageable);
            }
            model.addAttribute("searchTerm", searchTerm);
        } else {
            pageClientes = clientesRepository.findAll(pageable);
        }

        ClientesModel cliente;
        if (id != null) {
            cliente = clientesRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        } else {
            cliente = new ClientesModel();
        }

        model.addAttribute("usuario", cliente);
        model.addAttribute("usuarios", pageClientes.getContent());
        model.addAttribute("tiposUsuario", TipoUsuario.values());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageClientes.getTotalPages());
        model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());

        return "formularioUsuarios";
    }

    // ------------------- AGREGAR USUARIO -------------------
    @PostMapping("/agregarUsuario")
    @PreAuthorize("hasRole('ADMIN')")
    public String agregarUsuario(@ModelAttribute ClientesModel cliente) {
        clientesRepository.save(cliente);
        return "redirect:/formularioUsuarios";
    }

    // ------------------- FORMULARIO EDICIÓN -------------------
    @GetMapping("/formularioEdit2/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model) {
        ClientesModel usuario = clientesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        return "redirect:/formularioUsuarios";
    }

    // ------------------- EDITAR USUARIO -------------------
    @PostMapping("/editarUsuario")
    @PreAuthorize("hasRole('ADMIN')")
    public String editarUsuario(@ModelAttribute ClientesModel cliente) {
        clientesRepository.save(cliente);
        return "redirect:/formularioUsuarios";
    }

    // ------------------- ELIMINAR USUARIO -------------------
    @PostMapping("/eliminarUsuario/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminarUsuario(@PathVariable Long id) {
        clientesRepository.deleteById(id);
        return "redirect:/formularioUsuarios";
    }
}
