package com.example.demo.Controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@Controller
public class LoginController {




    @GetMapping("/login")
    public String mostrarFormularioLogin(
      @RequestParam(value = "error", required = false) String error,
      @RequestParam(value = "expired", required = false) String expired,
      @RequestParam(value = "invalid", required = false) String invalid,
    Model model) {
    if (error != null)
      model.addAttribute("Mensaje_Error", "Usuario o contraseña incorrectos.");
    if (expired != null)
      model.addAttribute("Mensaje_Expirado", "Tu sesión ha expirado. Ingresa nuevamente.");
    if (invalid != null)
      model.addAttribute("Mensaje_Invalido", "Sesión no válida. Inicia sesión.");
    return "login";
  }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/Menu_Inicio";
    }
}

