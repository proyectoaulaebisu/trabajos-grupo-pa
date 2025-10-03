/*package com.example.demo.Config;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Repository.UsuarioRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

@Configuration
public class DataLoader {

    
    

    @Bean
    CommandLineRunner seedDB(ProductoRepository productoRepo,
            ClientesRepository clienteRepo,
            CarritoRepository carritoRepo,
            CarritoProductoRepository carritoProductoRepo,
            UsuarioRepository usuarioRepo,
            PasswordEncoder passwordEncoder) {

            ArrayList<String> rol = new ArrayList<>();
            rol.add("Cliente");
            rol.add("Administrador");
            rol.add("Asesor");

        return args -> {
            Faker faker = new Faker(new Locale("es", "ES"));
            Random random = new Random();

            for (int i = 1; i <= 50; i++) {
                ClientesModel c = new ClientesModel();
                c.setId(i); // manual
                c.setNombre(faker.name().fullName());
                c.setFecha_nac(Date.valueOf(
                        LocalDate.of(1970 + random.nextInt(30), 1 + random.nextInt(12), 1 + random.nextInt(28))));
                c.setTelefono(faker.phoneNumber().phoneNumber());
                c.setEmail(faker.internet().emailAddress());

                c.setRol(rol.get(random.nextInt(3)));

                if(c.getRol().equals("Cliente")){
                    String clave = "Cliente" + i;
                    c.setContrasena(clave);
                    c.setContraseña_enc(passwordEncoder.encode(clave));
                    c.setSaldo(30000 + (3000000 - 30000) * random.nextDouble());
                    CarritoModel carrito = new CarritoModel();
                    carrito.setCostoCarrito(0.0f);
                    carritoRepo.save(carrito);
                }                    
                 else{
                    c.setContrasena("admin123");
                    c.setContraseña_enc(passwordEncoder.encode("admin123"));
                }
                c.setDireccion(faker.address().fullAddress());
                
                clienteRepo.save(c); 
                
            }
            System.out.println("Vaina dificil");
        };
    }
}*/