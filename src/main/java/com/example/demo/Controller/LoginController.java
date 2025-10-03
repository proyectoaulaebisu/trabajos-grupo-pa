package com.example.demo.Controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;



@Controller
public class LoginController {




    @GetMapping("/login")
    public String mostrarFormularioLogin(Model model) {
        return "login";
    }
/*
    @PostMapping("/login")
    public String login(@ModelAttribute("usuarioLogin") UsuarioLoginDto usuarioLogin,
                        Model model,
                        ) {
        String email = usuarioLogin.getEmail();
        String contrasena = usuarioLogin.getContrasena();

        ClientesModel cliente = clientesRepository.findByEmail(email);
        if (cliente != null && cliente.getContrasena().equals(contrasena)) {
            session.setAttribute("clienteLogueado", cliente);
            return "redirect:/Menu_Inicio";
        }

        UsuarioModel usuario = usuarioRepository.findByEmail(email);
        if (usuario != null && usuario.getContrasena().equals(contrasena)) {
            session.setAttribute("usuarioLogueado", usuario);

            String tipo = usuario.getUsrTipo();
            if (tipo == "Administrador" || tipo == "Asesor") {
                return "redirect:/vistaAdmin";
            }
        }

        if (ADMIN_EMAIL.equals(email) && ADMIN_PASSWORD.equals(contrasena)) {
        UsuarioModel admin = new UsuarioModel();
        admin.setEmail(ADMIN_EMAIL);
        admin.setNombre("Admin Predeterminado");
        admin.setUsrTipo("Administrador");

        session.setAttribute("usuarioLogueado", admin);
        return "redirect:/vistaAdmin";
    }

        model.addAttribute("error", "Credenciales incorrectas");
        return "login";
    }*/

  

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/Menu_Inicio";
    }
}

